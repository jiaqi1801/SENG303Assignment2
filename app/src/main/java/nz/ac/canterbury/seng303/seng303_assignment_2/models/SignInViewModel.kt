package nz.ac.canterbury.seng303.seng303_assignment_2.models

import InputTextFieldStateHolder
import android.content.Context
import android.widget.Toast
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

    val userName = InputTextFieldStateHolder(false,
                                            "abc123",
                                            "Username")

    val password = InputTextFieldStateHolder(true, "******", "Password")


    private fun resetViewModelState() {
        userName.reset()
        password.reset()
    }

    private fun checkPasswordValidity(password: String): Boolean {
        val containUpperCase = password.any {it.isUpperCase()}
        val containLowerCase = password.any {it.isLowerCase()}
        val containNumber = password.any {it.isDigit()}
        val length = password.length >= 6
        return containNumber && containLowerCase && containUpperCase && length
    }

    fun registerUser(username: String, password: String, firstName: String, lastName: String) {
        viewModelScope.launch {
            try {
                val user = userRepository.registerUser(username, password, firstName, lastName)
                UserSessionManager(context).createSession(user.uid)
                usernameError = null
                navController.navigate("UserProfile")
            } catch (e: Exception) {
                if(e.message?.contains("Username already exists") == true) {
                    usernameError = "Username already exists"
                } else {
                    usernameError = "Registration failed"
                }
            }
        }
    }

    fun submitRegistration() {
        var valid = true

        if (firstName.isBlank()) {
            firstNameError = "First name is required"
            valid = false
        }
        if (lastName.isBlank()) {
            lastNameError = "Last name is required"
            valid = false
        }
        if (userName.isBlank()) {
            usernameError = "Username is required"
            valid = false
        }
        if (password.isBlank()) {
            passwordError = "Password is required"
            valid = false
        } else if (!checkPasswordValidity(password)) {
            passwordError = "Password must have at least 6 characters, 1 upper, 1 lower, 1 number"
            valid = false
        }

        if (!valid) return

        registerUser(userName, password, firstName, lastName)

    }

    fun signIn() {
        viewModelScope.launch(Dispatchers.Main) {
            val resultOfValidation = userRepository.validateHashedPassword(
                userName.textFieldValue,
                password.textFieldValue
            )
            if (resultOfValidation) {
                // Login()
//                val user = userRepository.getUserById()
//                UserSessionManager(context).saveUserId(user.uid)
                resetViewModelState()
                navController.navigate("UserProfile")
            } else {
                resetViewModelState()
            }
        }
    }

    fun signUp() {
        viewModelScope.launch(Dispatchers.Main) {
            // TODO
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
                return@initializer SignInViewModel(
                        userRepository = userRepository,
                        navController =  navController
                )
            }
        }
    }

}