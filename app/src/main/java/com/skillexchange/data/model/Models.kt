package com.skillexchange.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// ── User / Skill Profile ──────────────────────────────────────────────────────

data class User(
    @DocumentId val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val profession: String = "",
    val skills: List<String> = emptyList(),
    val bio: String = "",
    val photoUrl: String = "",
    val location: String = "",
    val skillPoints: Int = 0,
    val trustScore: Float = 0f,
    val swapsCompleted: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

// ── Need Post (Skill Board) ───────────────────────────────────────────────────

enum class PostStatus { OPEN, IN_PROGRESS, FULFILLED, CANCELLED }
enum class UrgencyLevel { LOW, MEDIUM, HIGH }

data class NeedPost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val title: String = "",
    val description: String = "",
    val skillRequired: String = "",          // Category tag — filterable
    val urgency: UrgencyLevel = UrgencyLevel.MEDIUM,
    val pointsOffered: Int = 1,
    val status: PostStatus = PostStatus.OPEN,
    val location: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

// ── Swap Offer ────────────────────────────────────────────────────────────────

enum class SwapStatus {
    PENDING,        // Offer sent, awaiting acceptance
    ACCEPTED,       // Both agreed; work in progress
    REQUESTER_DONE, // Requester confirmed completion
    PROVIDER_DONE,  // Provider confirmed completion
    COMPLETED,      // Both confirmed → points + trust score update triggered
    DECLINED,
    CANCELLED
}

data class SwapOffer(
    @DocumentId val id: String = "",
    val postId: String = "",
    val requesterUid: String = "",
    val providerUid: String = "",
    val requesterName: String = "",
    val providerName: String = "",
    val skillOffered: String = "",           // What provider offers in return
    val hoursEstimated: Int = 1,
    val pointsAgreed: Int = 1,              // 1 hr = 1 pt
    val status: SwapStatus = SwapStatus.PENDING,
    val requesterConfirmed: Boolean = false,
    val providerConfirmed: Boolean = false,
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val completedAt: Timestamp? = null
)

// ── Chat Message ──────────────────────────────────────────────────────────────

data class ChatMessage(
    @DocumentId val id: String = "",
    val swapId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val isAiSuggestion: Boolean = false,
    @ServerTimestamp val timestamp: Timestamp? = null
)

// ── Skill Point Transaction ───────────────────────────────────────────────────

enum class TransactionType { EARNED, SPENT, GIFTED }

data class PointTransaction(
    @DocumentId val id: String = "",
    val userUid: String = "",
    val swapId: String = "",
    val type: TransactionType = TransactionType.EARNED,
    val points: Int = 0,
    val description: String = "",
    @ServerTimestamp val timestamp: Timestamp? = null
)

// ── Skill Categories (static list) ────────────────────────────────────────────

val SKILL_CATEGORIES = listOf(
    "Plumbing",
    "Electrical",
    "Carpentry",
    "Masonry",
    "Painting",
    "Welding",
    "Motor Repair",
    "Roofing",
    "Farming",
    "Tailoring",
    "Cooking",
    "Driving",
    "Other"
)
