package com.skillexchange.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.skillexchange.data.model.PointTransaction
import com.skillexchange.data.model.TransactionType
import com.skillexchange.data.model.User
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    private val usersCol = db.collection("users")
    private val txCol = db.collection("point_transactions")

    val currentUid: String? get() = auth.currentUser?.uid

    // ── Profile ───────────────────────────────────────────────────────────────

    suspend fun getUser(uid: String): User? =
        usersCol.document(uid).get().await().toObject(User::class.java)

    fun getUserFlow(uid: String): Flow<User?> = callbackFlow {
        val listener = usersCol.document(uid).addSnapshotListener { snap, _ ->
            trySend(snap?.toObject(User::class.java))
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveUser(user: User) {
        usersCol.document(user.uid).set(user).await()
    }

    suspend fun updateSkillPoints(uid: String, delta: Int) {
        db.runTransaction { tx ->
            val ref = usersCol.document(uid)
            val current = tx.get(ref).getLong("skillPoints")?.toInt() ?: 0
            tx.update(ref, "skillPoints", current + delta)
        }.await()
    }

    suspend fun incrementTrustScore(uid: String) {
        db.runTransaction { tx ->
            val ref = usersCol.document(uid)
            val snap = tx.get(ref)
            val current = snap.getDouble("trustScore")?.toFloat() ?: 0f
            val swaps = snap.getLong("swapsCompleted")?.toInt() ?: 0
            // Weighted average: trust grows with each swap
            val newScore = ((current * swaps) + 5f) / (swaps + 1)
            tx.update(ref, mapOf(
                "trustScore" to newScore,
                "swapsCompleted" to swaps + 1
            ))
        }.await()
    }

    // ── Point Transactions ────────────────────────────────────────────────────

    suspend fun recordTransaction(
        uid: String, swapId: String, type: TransactionType, points: Int, desc: String
    ) {
        txCol.add(
            PointTransaction(
                userUid = uid, swapId = swapId,
                type = type, points = points, description = desc
            )
        ).await()
    }

    fun getTransactionsFlow(uid: String): Flow<List<PointTransaction>> = callbackFlow {
        val listener = txCol
            .whereEqualTo("userUid", uid)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(PointTransaction::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    // ── Auth helpers ──────────────────────────────────────────────────────────

    fun signOut() = auth.signOut()
}
