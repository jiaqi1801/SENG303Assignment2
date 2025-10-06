package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class SignInViewModel(private val userRepository: UserRepository) : ViewModel() {
    var userName by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set

    var userCredentialsState by mutableStateOf(false)
        private set



    fun updateUserCredentialsState(newState: Boolean) {
        userCredentialsState = newState
    }

    fun updateUserName(newUsername: String) {
        userName = newUsername
    }

    fun updatePassword(newPassword: String) {
        password = newPassword
    }


    fun submitForm() {
        viewModelScope.launch(Dispatchers.IO) {
            // TO DO
        }
    }
    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                SignInViewModel(
                    userRepository = userRepository,
                )
            }
        }
    }

}