package nz.ac.canterbury.seng303.seng303_assignment_2.models

import InputTextFieldStateHolder
import android.app.Application
import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager


class SignUpViewModel(private val application: Application,
                      private val userRepository: UserRepository,
                      private val navController: NavController,
                      private val snackbarHostState: SnackbarHostState) : ViewModel() {

    val userName = InputTextFieldStateHolder(false,
                                            "abc123",
                                            "Username")


    val firstName = InputTextFieldStateHolder(false,
        "James",
        "Firstname"
    )
    val lastName = InputTextFieldStateHolder(false,
        "Blogs",
        "Lastname"
    )
    val password = InputTextFieldStateHolder(true,
            "********",
            "Password"
    )


    private fun resetViewModelState() {
        userName.reset()
        password.reset()
        firstName.reset()
        lastName.reset()
    }

    fun signUp() {
        viewModelScope.launch {
            try {
                val user = userRepository.registerUser(
                    userName.textFieldValue,
                    password.textFieldValue,
                    firstName.textFieldValue,
                    lastName.textFieldValue
                )
                val userInDb = userRepository.userInDb(userName.textFieldValue)
                if (userInDb) {
                    UserSessionManager(application).createSession(user.uid)
                    navController.navigate("UserProfile")
                    resetViewModelState()
                } else {
                    snackbarHostState.showSnackbar("User login could not be found.")
                }
            } catch (e: Exception) {
                if (e.message?.contains("Username already exists") == true) {

                }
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

                return SignUpViewModel(
                    applicationTyped,
                    userRepository,
                    navController,
                    snackbarHostState
                ) as T
            }
        }
    }
}