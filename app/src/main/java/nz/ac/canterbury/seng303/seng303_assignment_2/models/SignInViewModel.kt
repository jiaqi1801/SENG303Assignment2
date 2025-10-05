package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SignInViewModel : ViewModel() {
    var userName by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set


    fun updateUserName(newUsername: String) {
        userName = newUsername
    }

    fun updatePassword(newPassword: String) {
        password = newPassword
    }


    fun submit() {
        viewModelScope.launch(Dispatchers.IO) {
            // TO DO
        }
    }
}