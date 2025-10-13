package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class GamePlayViewModel(
    val userRepository: UserRepository
) : ViewModel() {

    private val _distance = MutableStateFlow(0F)
    val distance: StateFlow<Float> = _distance

    private val _points = MutableStateFlow(0)
    val points: StateFlow<Int> = _points

    fun addDistance(distanceKM: Float) {
        _distance.update { it + distanceKM }
    }

    fun addPoints(points: Int) {
        _points.update { it + points }
    }

    fun saveGameResultsToDB(userId: Int) {
        viewModelScope.launch {
            userRepository.updatePoints(userId, _points.value)
            userRepository.updateDistance(userId, _distance.value)
        }
    }

    fun clear() {
        _distance.update { 0F }
        _points.update { 0 }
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