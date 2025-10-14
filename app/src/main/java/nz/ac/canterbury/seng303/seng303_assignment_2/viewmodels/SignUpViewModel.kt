package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import InputTextFieldStateHolder
import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.R

class SignUpViewModel(private val application: Application,
                      private val userRepository: UserRepository,
                      private val navController: NavController,
                      private val snackbarHostState: SnackbarHostState
) : ViewModel() {

    val userName = InputTextFieldStateHolder(application,
                                            false,
                                            application.getString(R.string.enter_username),
                                            application.getString(R.string.username_))


    val firstName = InputTextFieldStateHolder(
        application,
        false,
        application.getString(R.string.example_firstname),
        application.getString(R.string.firstname)
    )
    val lastName = InputTextFieldStateHolder(application,
        false,
        application.getString(R.string.example_lastname),
        application.getString(R.string.lastname)
    )
    val password = InputTextFieldStateHolder(
        application,
        true,
        application.getString(R.string.enter_password),
            application.getString(R.string.password)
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
                    val userSaved = userRepository.getUserByUserName(user.userName)
                    val session = UserSessionManager(application)
                    session.clearSession()
                    session.createSession(userSaved.uid)
                    resetViewModelState()
                    navController.navigate("UserProfile")
                } else {
                    snackbarHostState.showSnackbar(application.getString(R.string.user_login_not_found))
                }
            } catch (e: Exception) {
                if (e.message?.contains(application.getString(R.string.username_already_exists)) == true) {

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