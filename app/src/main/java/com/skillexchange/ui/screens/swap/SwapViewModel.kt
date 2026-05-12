package com.skillexchange.ui.screens.swap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.data.model.ChatMessage
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.SwapOffer
import com.skillexchange.data.model.User
import com.skillexchange.data.repository.GeminiRepository
import com.skillexchange.data.repository.NeedPostRepository
import com.skillexchange.data.repository.SwapRepository
import com.skillexchange.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SwapViewModel @Inject constructor(
    private val swapRepo: SwapRepository,
    private val postRepo: NeedPostRepository,
    private val userRepo: UserRepository,
    private val gemini: GeminiRepository
) : ViewModel() {

    val currentUid: String? get() = userRepo.currentUid

    private val _post = MutableStateFlow<NeedPost?>(null)
    val post = _post.asStateFlow()

    private val _aiSuggestion = MutableStateFlow<String?>(null)
    val aiSuggestion = _aiSuggestion.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    // ── Post Loading ──────────────────────────────────────────────────────────

    fun loadPost(postId: String) {
        viewModelScope.launch {
            val p = postRepo.getPost(postId)
            _post.value = p
            if (p != null) {
                generateSwapSuggestion(p)
            }
        }
    }

    // ── Offers ────────────────────────────────────────────────────────────────

    fun getOffersForPost(postId: String) = swapRepo.getOffersForPost(postId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getMySwaps() = userRepo.currentUid?.let { uid ->
        swapRepo.getMySwapsFlow(uid)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    } ?: MutableStateFlow(emptyList<SwapOffer>()).asStateFlow()

    fun generateSwapSuggestion(post: NeedPost) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            val user = userRepo.getUser(uid) ?: return@launch
            _aiSuggestion.value = gemini.suggestSwapSkill(post, user)
        }
    }

    fun sendOffer(
        post: NeedPost,
        skillOffered: String,
        hours: Int,
        message: String
    ) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            _loading.value = true
            val user = userRepo.getUser(uid)
            runCatching {
                swapRepo.createOffer(SwapOffer(
                    postId = post.id,
                    requesterUid = post.authorUid,
                    providerUid = uid,
                    requesterName = post.authorName,
                    providerName = user?.name ?: "Technician",
                    skillOffered = skillOffered,
                    hoursEstimated = hours,
                    pointsAgreed = hours,   // 1 hr = 1 pt
                    message = message
                ))
            }
            _loading.value = false
        }
    }

    fun acceptOffer(swapId: String) = viewModelScope.launch { swapRepo.acceptOffer(swapId) }
    fun declineOffer(swapId: String) = viewModelScope.launch { swapRepo.declineOffer(swapId) }

    fun confirmCompletion(swapId: String) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            _loading.value = true
            runCatching { swapRepo.confirmCompletion(swapId, uid) }
            _loading.value = false
        }
    }

    // ── Chat ──────────────────────────────────────────────────────────────────

    fun getChatFlow(swapId: String): Flow<List<ChatMessage>> = swapRepo.getChatFlow(swapId)

    fun sendMessage(swapId: String, text: String) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            val user = userRepo.getUser(uid)
            swapRepo.sendMessage(ChatMessage(
                swapId = swapId,
                senderUid = uid,
                senderName = user?.name ?: "User",
                text = text
            ))
        }
    }
}
