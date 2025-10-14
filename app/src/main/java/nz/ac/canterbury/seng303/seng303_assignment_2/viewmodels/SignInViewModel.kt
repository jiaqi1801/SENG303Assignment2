package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import InputTextFieldStateHolder
import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.R

class SignInViewModel(
    private val application: Application,
    private val userRepository: UserRepository,
    private val navController: NavController,
    private val snackbarHostState: SnackbarHostState
) : ViewModel() {

    val userName = InputTextFieldStateHolder(
        application,
        false,
        application.getString(R.string.enter_username),
        application.getString(R.string.username_)
    )

    val password = InputTextFieldStateHolder(
        application,
        true,
        application.getString(R.string.enter_password),
        application.getString(R.string.password))

    private fun resetViewModelState() {
        userName.reset()
        password.reset()
    }

    private fun checkPasswordValidity(password: String): Boolean {
        val containUpperCase = password.any { it.isUpperCase() }
        val containLowerCase = password.any { it.isLowerCase() }
        val containNumber = password.any { it.isDigit() }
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
                val session = UserSessionManager(application)
                session.clearSession()
                session.createSession(userDetails.uid)
                resetViewModelState()
                navController.navigate("UserProfile")
            } else {
                viewModelScope.launch {
                    snackbarHostState.showSnackbar(application.getString(R.string.user_password_not_found))
                }
                userName.resetAsInvalid()
                password.resetAsInvalid()
            }

        }
    }

    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val NAV_CONTROLLER = object : CreationExtras.Key<NavController> {}
        val APPLICATION_KEY = object : CreationExtras.Key<Application> {}

        val SNACKBAR_HOST = object : CreationExtras.Key<SnackbarHostState> {}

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
                val snackbarHostState = extras[SNACKBAR_HOST] as SnackbarHostState

                val applicationTyped = application as Application
                // Create a SavedStateHandle for this ViewModel from extras

                return SignInViewModel(
                    applicationTyped,
                    userRepository,
                    navController,
                    snackbarHostState
                ) as T
            }
        }
    }
}