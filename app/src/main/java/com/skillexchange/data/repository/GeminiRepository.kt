package com.skillexchange.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.skillexchange.BuildConfig
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor() {

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    // ── 1. Swap Match Suggestions ─────────────────────────────────────────────
    // Given a Need Post, return a short suggestion of what skill to offer back

    suspend fun suggestSwapSkill(post: NeedPost, currentUser: User): String {
        val prompt = """
            You are a rural skill-barter assistant helping village technicians swap services.
            
            A villager posted this need:
            Title: ${post.title}
            Skill required: ${post.skillRequired}
            Description: ${post.description}
            
            The person wanting to help has these skills: ${currentUser.skills.joinToString()}
            
            Suggest in 1-2 short sentences what skill they could offer in return for a fair swap.
            Be specific and practical. No markdown, no bullet points.
        """.trimIndent()

        return runCatching {
            model.generateContent(prompt).text?.trim() ?: "Suggest a relevant skill from your profile."
        }.getOrDefault("Could not generate suggestion. Try writing your own offer!")
    }

    // ── 2. Auto Skill Categorisation ─────────────────────────────────────────
    // Given a freetext skill description, return the best matching category

    suspend fun categoriseSkill(description: String, categories: List<String>): String {
        val prompt = """
            You are categorising rural skills for a barter platform.
            
            Skill description: "$description"
            
            Available categories: ${categories.joinToString()}
            
            Return ONLY the single best matching category name from the list above. Nothing else.
        """.trimIndent()

        return runCatching {
            model.generateContent(prompt).text?.trim() ?: categories.last()
        }.getOrDefault(categories.last())
    }

    // ── 3. Chat Reply Assist ──────────────────────────────────────────────────
    // Suggest a polite chat reply for swap negotiation

    suspend fun suggestChatReply(
        conversationHistory: List<String>,
        currentUserName: String,
        context: String
    ): String {
        val history = conversationHistory.takeLast(6).joinToString("\n")
        val prompt = """
            You help rural technicians negotiate skill swaps politely and clearly.
            
            Context: $context
            Recent chat:
            $history
            
            Suggest a short, friendly reply for $currentUserName (1-2 sentences max).
            Write in simple English suitable for a villager. No markdown.
        """.trimIndent()

        return runCatching {
            model.generateContent(prompt).text?.trim() ?: ""
        }.getOrDefault("")
    }

    // ── 4. Profile Bio Generator ──────────────────────────────────────────────

    suspend fun generateProfileBio(user: User): String {
        val prompt = """
            Write a 2-sentence professional bio for a rural technician on a skill-barter platform.
            Name: ${user.name}
            Profession: ${user.profession}
            Skills: ${user.skills.joinToString()}
            Location: ${user.location}
            Swaps completed: ${user.swapsCompleted}
            
            Keep it warm, community-focused, and simple. No markdown.
        """.trimIndent()

        return runCatching {
            model.generateContent(prompt).text?.trim() ?: ""
        }.getOrDefault("")
    }
}
