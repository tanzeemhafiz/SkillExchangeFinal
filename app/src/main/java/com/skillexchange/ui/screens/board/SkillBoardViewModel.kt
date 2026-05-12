package com.skillexchange.ui.screens.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.data.model.NeedPost
import com.skillexchange.data.model.SKILL_CATEGORIES
import com.skillexchange.data.repository.NeedPostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class SkillBoardViewModel @Inject constructor(
    private val postRepo: NeedPostRepository
) : ViewModel() {

    private val _selectedSkill = MutableStateFlow<String?>(null)
    val selectedSkill = _selectedSkill.asStateFlow()

    // Loading state — true until first emission from Firestore
    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val posts: StateFlow<List<NeedPost>> = _selectedSkill
        .flatMapLatest { filter -> postRepo.getOpenPostsFlow(filter) }
        .onEach { _isLoading.value = false }   // ← stop loading once data arrives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories = SKILL_CATEGORIES

    fun setSkillFilter(skill: String?) {
        _isLoading.value = true
        _selectedSkill.value = if (skill == _selectedSkill.value) null else skill
    }
}
