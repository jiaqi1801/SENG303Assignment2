package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class GamePlayViewModel(
    val userRepository: UserRepository
) : ViewModel() {

    private val _distance = MutableStateFlow(0F)
    val distance: StateFlow<Float> = _distance

    fun getDistance(userId: Int) {
        viewModelScope.launch {
            _distance.value = userRepository.getDistance(userId)
        }
    }

    fun updateDistance(userId: Int, distanceKM: Float) {
        _distance.value = distanceKM
        viewModelScope.launch {
            userRepository.updateDistance(userId, distanceKM)
        }
    }

    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                GamePlayViewModel(
                    userRepository = userRepository
                )
            }
        }
    }
}