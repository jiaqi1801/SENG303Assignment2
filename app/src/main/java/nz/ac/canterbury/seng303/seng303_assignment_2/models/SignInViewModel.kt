package nz.ac.canterbury.seng303.seng303_assignment_2.models

import InputTextFieldStateHolder
import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY

import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope

import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager

class SignInViewModel(
    private val application: Application,
    private val userRepository: UserRepository,
    private val navController: NavController
) : ViewModel() {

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


    fun signIn() {
        viewModelScope.launch(Dispatchers.Main) {
            val userCredentialsValid = userRepository.validateHashedPassword(
                userName.textFieldValue,
                password.textFieldValue
            )
            if (userCredentialsValid) {
                val userDetails = userRepository.getUserByUserName(userName.textFieldValue)
                UserSessionManager(application).createSession(userDetails.uid)
                resetViewModelState()
                navController.navigate("UserProfile")
            } else {
                userName.updateFieldState()
                password.updateFieldState()
            }
        }
    }
    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val NAV_CONTROLLER = object : CreationExtras.Key<NavController> {}
        val APPLICATION_KEY = object : CreationExtras.Key<Application> {}


        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                // Get the Application object from extras
                val application = checkNotNull(extras[APPLICATION_KEY])

                val userRepository = extras[USER_REPOSITORY] as UserRepository
                val navController = extras[NAV_CONTROLLER] as NavController

                val applicationTyped = application as Application
                // Create a SavedStateHandle for this ViewModel from extras

                return SignInViewModel(
                    applicationTyped,
                    userRepository,
                    navController
                ) as T
            }
        }
    }
}