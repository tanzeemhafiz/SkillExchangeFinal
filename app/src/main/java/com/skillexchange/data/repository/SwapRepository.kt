package com.skillexchange.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillexchange.data.model.ChatMessage
import com.skillexchange.data.model.SwapOffer
import com.skillexchange.data.model.SwapStatus
import com.skillexchange.data.model.TransactionType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SwapRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val userRepo: UserRepository
) {
    private val swapsCol = db.collection("swaps")
    private val chatCol = db.collection("chat_messages")

    // ── Offers ────────────────────────────────────────────────────────────────

    suspend fun createOffer(offer: SwapOffer): String =
        swapsCol.add(offer).await().id

    fun getOffersForPost(postId: String): Flow<List<SwapOffer>> = callbackFlow {
        val listener = swapsCol.whereEqualTo("postId", postId)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(SwapOffer::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    fun getMySwapsFlow(uid: String): Flow<List<SwapOffer>> = callbackFlow {
        val listener = swapsCol
            .whereIn("status", listOf(
                SwapStatus.ACCEPTED.name,
                SwapStatus.PENDING.name,
                SwapStatus.REQUESTER_DONE.name,
                SwapStatus.PROVIDER_DONE.name
            ))
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val all = snap?.toObjects(SwapOffer::class.java) ?: emptyList()
                trySend(all.filter { it.requesterUid == uid || it.providerUid == uid })
            }
        awaitClose { listener.remove() }
    }

    suspend fun acceptOffer(swapId: String) {
        swapsCol.document(swapId).update("status", SwapStatus.ACCEPTED.name).await()
    }

    suspend fun declineOffer(swapId: String) {
        swapsCol.document(swapId).update("status", SwapStatus.DECLINED.name).await()
    }

    // ── SUCCESS CRITERIA: Trust Score only updates after BOTH confirm ─────────

    suspend fun confirmCompletion(swapId: String, uid: String) {
        db.runTransaction { tx ->
            val ref = swapsCol.document(swapId)
            val snap = tx.get(ref)
            val swap = snap.toObject(SwapOffer::class.java) ?: return@runTransaction

            val isRequester = swap.requesterUid == uid
            val isProvider  = swap.providerUid == uid

            val updates = mutableMapOf<String, Any>()
            if (isRequester) updates["requesterConfirmed"] = true
            if (isProvider)  updates["providerConfirmed"] = true

            val requesterDone = if (isRequester) true else swap.requesterConfirmed
            val providerDone  = if (isProvider)  true else swap.providerConfirmed

            if (requesterDone && providerDone) {
                // Both confirmed → swap is COMPLETED
                updates["status"] = SwapStatus.COMPLETED.name
                updates["completedAt"] = com.google.firebase.Timestamp.now()
            } else {
                updates["status"] = if (isRequester)
                    SwapStatus.REQUESTER_DONE.name else SwapStatus.PROVIDER_DONE.name
            }
            tx.update(ref, updates)
        }.await()

        // After transaction: check if fully complete and trigger rewards
        val finalSwap = swapsCol.document(swapId).get().await().toObject(SwapOffer::class.java)
        if (finalSwap?.status == SwapStatus.COMPLETED) {
            triggerSwapRewards(finalSwap)
        }
    }

    private suspend fun triggerSwapRewards(swap: SwapOffer) {
        val pts = swap.pointsAgreed

        // Transfer Skill Points: provider earns, requester spends
        userRepo.updateSkillPoints(swap.providerUid, +pts)
        userRepo.updateSkillPoints(swap.requesterUid, -pts)

        // Record ledger entries
        userRepo.recordTransaction(swap.providerUid, swap.id, TransactionType.EARNED, pts,
            "Earned from swap with ${swap.requesterName}")
        userRepo.recordTransaction(swap.requesterUid, swap.id, TransactionType.SPENT, pts,
            "Spent on swap with ${swap.providerName}")

        // Increment Trust Score for BOTH parties — only on full completion
        userRepo.incrementTrustScore(swap.providerUid)
        userRepo.incrementTrustScore(swap.requesterUid)
    }

    // ── Chat ──────────────────────────────────────────────────────────────────

    fun getChatFlow(swapId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = chatCol
            .whereEqualTo("swapId", swapId)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(ChatMessage::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    suspend fun sendMessage(message: ChatMessage) {
        chatCol.add(message).await()
    }
}
