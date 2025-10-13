package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

class SettingsViewModel(): ViewModel() {
    var isDarkMode by mutableStateOf(false)
        private set

    fun updateIsDarkMode(newState: Boolean) {
        isDarkMode = newState
    }

    companion object {

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                // Get the dependency in your factory
                return@initializer SettingsViewModel()
            }
        }
    }


}