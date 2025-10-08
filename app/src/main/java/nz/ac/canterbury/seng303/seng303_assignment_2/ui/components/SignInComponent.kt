package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable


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

                Button(onClick = {submitAccountForm()}) {

                }
        }
}



