package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

data class UserProfileState(
    val user: User? = null,
    val leaderboardRank: Int = 0,
    val description: String = ""
)

class UserProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {
    private val state = MutableStateFlow(UserProfileState())
    val uiState = state.asStateFlow()
    fun loadUserProfile(userId: Int) {
        if (userId == -1) {
            state.value = UserProfileState(
                user = null,
                leaderboardRank = 0,
                description = ""
            )
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                val user = userRepository.getUserById(userId)
                val leaderboardRank = userRepository.getUserRank(userId)
                val description = user?.description ?: ""

                state.value = UserProfileState(
                    user = user,
                    leaderboardRank = leaderboardRank
                )
            }
        }
    }

    fun getUserRank(userId: Int, onResult: (Int) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val rank = userRepository.getUserRank(userId)
            onResult(rank)
        }
    }

    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY]!!
                UserProfileViewModel(userRepository)
            }
        }
    }
}


