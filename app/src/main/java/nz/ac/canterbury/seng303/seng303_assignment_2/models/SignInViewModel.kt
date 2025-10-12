package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager

class SignInViewModel(private val userRepository: UserRepository,
                      private val navController: NavController) : ViewModel() {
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

    private fun resetViewModelState() {
        updateUserName("")
        updatePassword("")
        updateUserCredentialsState(false)
    }


    fun submitForm() {
        viewModelScope.launch(Dispatchers.Main) {
            val resultOfValidation = userRepository.validateHashedPassword(userName, password)
            if (resultOfValidation) {
                val user = userRepository.getUserByUserName(userName)
                UserSessionManager(context).saveUserId(user.uid)
                resetViewModelState()
                navController.navigate("UserProfile")
            } else {
                updateUserCredentialsState(false)
            }
        }
    }
    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val NAV_CONTROLLER = object : CreationExtras.Key<NavController> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                val navController = this[NAV_CONTROLLER] as NavController
                SignInViewModel(
                    userRepository = userRepository,
                    navController =  navController
                )
            }
        }
    }

}