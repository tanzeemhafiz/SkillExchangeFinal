package com.skillexchange.ui.screens.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.SKILL_CATEGORIES
import com.skillexchange.data.model.UrgencyLevel
import com.skillexchange.data.repository.GeminiRepository
import com.skillexchange.data.repository.NeedPostRepository
import com.skillexchange.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    private val postRepo: NeedPostRepository,
    private val userRepo: UserRepository,
    private val gemini: GeminiRepository
) : ViewModel() {

    val categories = SKILL_CATEGORIES
    private val _posting = MutableStateFlow(false)
    val posting = _posting.asStateFlow()
    private val _done = MutableStateFlow(false)
    val done = _done.asStateFlow()
    private val _suggestedCategory = MutableStateFlow<String?>(null)
    val suggestedCategory = _suggestedCategory.asStateFlow()

    fun autoDetectCategory(description: String) {
        if (description.length < 10) return
        viewModelScope.launch {
            _suggestedCategory.value = gemini.categoriseSkill(description, categories)
        }
    }

    fun createPost(
        title: String, description: String, skillRequired: String,
        urgency: UrgencyLevel, points: Int
    ) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            _posting.value = true
            runCatching {
                val user = userRepo.getUser(uid)
                postRepo.createPost(NeedPost(
                    authorUid = uid,
                    authorName = user?.name ?: "Villager",
                    title = title,
                    description = description,
                    skillRequired = skillRequired,
                    urgency = urgency,
                    pointsOffered = points
                ))
                _done.value = true
            }
            _posting.value = false
        }
    }
}
