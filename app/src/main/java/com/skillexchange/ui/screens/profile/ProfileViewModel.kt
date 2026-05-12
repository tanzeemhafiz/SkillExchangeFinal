package com.skillexchange.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.data.model.SKILL_CATEGORIES
import com.skillexchange.data.model.User
import com.skillexchange.data.repository.GeminiRepository
import com.skillexchange.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepo: UserRepository,
    private val gemini: GeminiRepository
) : ViewModel() {

    val currentUid: String? get() = userRepo.currentUid

    // ── UI State ──────────────────────────────────────────────────────────────
    private val _user       = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _saving     = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    private val _saved      = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    private val _aiBio      = MutableStateFlow<String?>(null)
    val aiBio = _aiBio.asStateFlow()

    val skillCategories = SKILL_CATEGORIES

    // ── Load user profile from Firestore in real-time ─────────────────────────
    fun loadProfile(uid: String) {
        viewModelScope.launch {
            userRepo.getUserFlow(uid).collect { u ->
                _user.value = u
            }
        }
    }

    // ── Save profile — persists to Firestore permanently ─────────────────────
    fun saveProfile(
        name: String,
        profession: String,
        skills: List<String>,   // list of selected skill tags
        bio: String,
        location: String
    ) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            _saving.value = true
            runCatching {
                val existing = userRepo.getUser(uid) ?: User(uid = uid)
                val updated = existing.copy(
                    uid        = uid,
                    name       = name.trim(),
                    profession = profession.trim(),
                    skills     = skills,          // saved as a list to Firestore
                    bio        = bio.trim(),
                    location   = location.trim()
                )
                userRepo.saveUser(updated)
                _user.value = updated
                _saved.value = true
            }.onFailure {
                // surface error if needed
            }
            _saving.value = false
        }
    }

    // ── Add / remove a single skill tag ───────────────────────────────────────
    fun toggleSkill(skill: String, currentSkills: List<String>): List<String> {
        return if (skill in currentSkills) currentSkills - skill
        else currentSkills + skill
    }

    // ── Generate AI bio ───────────────────────────────────────────────────────
    fun generateBio(name: String, profession: String, skills: List<String>, location: String) {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            val tempUser = User(
                uid = uid, name = name, profession = profession,
                skills = skills, location = location,
                swapsCompleted = _user.value?.swapsCompleted ?: 0
            )
            _aiBio.value = gemini.generateProfileBio(tempUser)
        }
    }

    fun resetSaved() { _saved.value = false }
}
