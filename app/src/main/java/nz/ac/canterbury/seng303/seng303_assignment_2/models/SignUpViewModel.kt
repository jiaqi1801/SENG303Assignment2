package nz.ac.canterbury.seng303.seng303_assignment_2.models

import InputTextFieldStateHolder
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


class SignUpViewModel(private val userRepository: UserRepository,
                      private val navController: NavController) : ViewModel() {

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
        viewModelScope.launch(Dispatchers.Main) {

        }
    }

    companion object {
        val USER_REPOSITORY = object : CreationExtras.Key<UserRepository> {}
        val NAV_CONTROLLER = object : CreationExtras.Key<NavController> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val userRepository = this[USER_REPOSITORY] as UserRepository
                val navController = this[NAV_CONTROLLER] as NavController
                return@initializer SignUpViewModel(
                        userRepository = userRepository,
                        navController =  navController
                )
            }
        }
    }
}