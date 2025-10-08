package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class GamePlayViewModel(
    val userRepository: UserRepository,
    val userId: Int
): ViewModel() {

    private val _distance = MutableStateFlow(0F)
    val distance: StateFlow<Float> = _distance

    fun getLatestDistanceFromDB() {
        viewModelScope.launch {
            userRepository.getDistance(userId)
        }
    }

    fun updateDistance(distanceKM: Float) {
        _distance.value = distanceKM
        viewModelScope.launch {
            userRepository.updateDistance(userId, distanceKM)
        }
    }
}