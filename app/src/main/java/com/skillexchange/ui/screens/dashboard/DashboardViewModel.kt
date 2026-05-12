package com.skillexchange.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillexchange.data.model.PointTransaction
import com.skillexchange.data.model.User
import com.skillexchange.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userRepo: UserRepository
) : ViewModel() {

    val currentUid: String? get() = userRepo.currentUid

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _transactions = MutableStateFlow<List<PointTransaction>>(emptyList())
    val transactions = _transactions.asStateFlow()

    // ── Load everything from Firestore in real-time ───────────────────────────
    // Skills, points, trust score are all live — they update instantly when changed
    fun loadDashboard() {
        val uid = userRepo.currentUid ?: return
        viewModelScope.launch {
            // Real-time user profile (skills, points, trust score)
            launch {
                userRepo.getUserFlow(uid).collect { u ->
                    // Handle new users who don't have a document in Firestore yet
                    _user.value = u ?: User(uid = uid)
                }
            }
            // Real-time transaction history
            launch {
                userRepo.getTransactionsFlow(uid).collect { txs ->
                    _transactions.value = txs
                }
            }
        }
    }

    fun signOut() = userRepo.signOut()
}
