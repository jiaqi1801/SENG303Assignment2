package nz.ac.canterbury.seng303.seng303_assignment_2.view

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import java.security.SecureRandom




@Composable
fun SignInComponent(userNameField: String,
                    updateUserName: (value: String)-> Unit,
                    passwordField: String,
                    updatePasswordField: (value: String) -> Unit,
                    submitAccountForm: () -> Unit) {

    return Column () {
                TextField(userNameField,
                    onValueChange = {it -> updateUserName(it)})

                TextField(passwordField,
                    onValueChange = {it -> updatePasswordField(it)})
        }
}



