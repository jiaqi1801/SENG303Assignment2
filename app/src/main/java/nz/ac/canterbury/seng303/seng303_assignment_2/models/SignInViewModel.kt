package nz.ac.canterbury.seng303.seng303_assignment_2.models

import android.content.Context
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

class SignInViewModel(
    private val userRepository: UserRepository,
    private val navController: NavController,
    private val context: Context
) : ViewModel() {
    var userName by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var userCredentialsState by mutableStateOf(false)
        private set

    var usernameError by mutableStateOf<String?>(null)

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

    fun checkPasswordValidity(password: String): Boolean {
        val containUpperCase = password.any {it.isUpperCase()}
        val containLowerCase = password.any {it.isLowerCase()}
        val containNumber = password.any {it.isDigit()}
        val length = password.length >= 6
        return containNumber && containLowerCase && containUpperCase && length
    }

    fun registerUser(username: String, password: String, firstName: String, lastName: String) {
        viewModelScope.launch {
            try {
                userRepository.registerUser(username, password, firstName, lastName)
                usernameError = null
            } catch (e: Exception) {
                if(e.message?.contains("Username already exists") == true) {
                    usernameError = "Username already exists"
                } else {
                    usernameError = "Registration failed"
                }
            }
        }
    }

    fun submitForm() {
        viewModelScope.launch(Dispatchers.Main) {
            val resultOfValidation = userRepository.validateHashedPassword(userName, password)
            if (resultOfValidation) {
//                val user = userRepository.getUserById()
//                UserSessionManager(context).saveUserId(user.uid)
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
        val CONTEXT = object : CreationExtras.Key<Context> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                val navController = this[NAV_CONTROLLER] as NavController
                val context = this[CONTEXT] as Context
                SignInViewModel(
                    userRepository = userRepository,
                    navController =  navController,
                    context = context
                )
            }
        }
    }

}