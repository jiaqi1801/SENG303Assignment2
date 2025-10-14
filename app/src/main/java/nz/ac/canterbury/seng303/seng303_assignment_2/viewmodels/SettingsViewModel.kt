package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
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
import nz.ac.canterbury.seng303.seng303_assignment_2.models.FoodColours
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Pacman
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserPreferences
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager

class SettingsViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    var lastLoadedUser by mutableIntStateOf(-1)
        private set
    private val _selectedPacman = MutableStateFlow(Pacman.defaultPacman())
    val selectedPacman: StateFlow<Pacman> = _selectedPacman
    private val _selectedColour = MutableStateFlow(FoodColours.PINK)
    val selectedColour: StateFlow<Color> = _selectedColour

    var isDarkMode by mutableStateOf(false)
        private set

    fun updateIsDarkMode(newState: Boolean) {
        isDarkMode = newState
    }


    fun selectPacman(pacman: Pacman) {
        _selectedPacman.update { pacman }
    }

    fun logout() {
        _selectedPacman.update { Pacman.defaultPacman() }
        _selectedColour.update { FoodColours.PINK }
        updateIsDarkMode(false)
    }

    fun selectColour(colour: Color) {
        _selectedColour.update { colour }
    }

    fun getPreferences(userId: Int) {
        if (lastLoadedUser == userId) {
            return
        }
        lastLoadedUser = userId
        viewModelScope.launch {
            val userPreferences: UserPreferences? = userRepository.getPreferences(userId)
            if (userPreferences != null) {
                _selectedPacman.update { userPreferences.pacman }
                _selectedColour.update { userPreferences.foodColour }
            }
        }
    }

    fun savePreferences() {
        viewModelScope.launch {
            val userPreferences = UserPreferences(selectedColour.value, selectedPacman.value)
            userRepository.updatePreferences(sessionManager.getUserId(), userPreferences)
        }
    }

    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val SESSION = object : CreationExtras.Key<UserSessionManager> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                val sessionManager = this[SESSION] as UserSessionManager

                SettingsViewModel(
                    userRepository = userRepository,
                    sessionManager
                )
            }
        }
    }
}