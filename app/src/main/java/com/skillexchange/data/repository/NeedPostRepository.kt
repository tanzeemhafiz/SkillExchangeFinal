package com.skillexchange.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.PostStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NeedPostRepository @Inject constructor(
    private val db: FirebaseFirestore
) {
    private val postsCol = db.collection("need_posts")

    // ── Single Post ──────────────────────────────────────────────────────────

    suspend fun getPost(postId: String): NeedPost? =
        postsCol.document(postId).get().await().toObject(NeedPost::class.java)

    // ── Real-time board (all open posts, newest first) ────────────────────────

    fun getOpenPostsFlow(skillFilter: String? = null): Flow<List<NeedPost>> = callbackFlow {
        // ── Simple query — no composite index needed ──────────────────────────
        // We fetch all posts and filter client-side to avoid Firestore index errors.
        // For production scale use composite indexes; for student project this is fine.
        val listener = postsCol
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val all = snap?.toObjects(NeedPost::class.java) ?: emptyList()

                // Filter: only OPEN posts
                var result = all.filter { it.status == PostStatus.OPEN }

                // SUCCESS CRITERIA: filter by skillRequired if a filter is set
                if (!skillFilter.isNullOrBlank()) {
                    result = result.filter { it.skillRequired == skillFilter }
                }

                // Sort newest first by createdAt (nulls last)
                result = result.sortedByDescending { it.createdAt?.seconds ?: 0L }

                trySend(result)
            }
        awaitClose { listener.remove() }
    }

    fun getMyPostsFlow(uid: String): Flow<List<NeedPost>> = callbackFlow {
        val listener = postsCol
            .whereEqualTo("authorUid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObjects(NeedPost::class.java) ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(post: NeedPost): String {
        val ref = postsCol.add(post).await()
        return ref.id
    }

    suspend fun updatePostStatus(postId: String, status: PostStatus) {
        postsCol.document(postId).update("status", status.name).await()
    }

    suspend fun deletePost(postId: String) {
        postsCol.document(postId).delete().await()
    }
}
