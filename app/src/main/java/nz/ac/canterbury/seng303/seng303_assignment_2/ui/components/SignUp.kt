package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState


@Composable
fun SignUp(signUp: () -> Unit,
                  userName: InputTextFieldStateHolder,
                  password: InputTextFieldStateHolder,
                  firstName: InputTextFieldStateHolder,
                  lastName: InputTextFieldStateHolder) {
    return Column() {
        TextField(userName.textFieldValue,
            onValueChange = {it -> userName.updateTextField(it) },
            label = {Text(userName.labelText)},
            isError = userName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(userName.helperText)},
            placeholder = {Text(userName.placeHolderText)}
        )


        TextField(firstName.textFieldValue,
            onValueChange = {it -> firstName.updateTextField(it) },
            label = {Text(firstName.labelText)},
            isError = firstName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(firstName.helperText)},
            placeholder = {Text(firstName.placeHolderText)}
        )

        TextField(lastName.textFieldValue,
            onValueChange = {it -> lastName.updateTextField(it) },
            label = {Text(lastName.labelText)},
            isError = lastName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(lastName.helperText)},
            placeholder = {Text(lastName.placeHolderText)},
        )

        TextField(password.textFieldValue,
            onValueChange = {it -> password.updateTextField(it) },
            label = {Text(password.labelText)},
            isError = password.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(password.helperText)},
            placeholder = {Text(password.placeHolderText)},
            visualTransformation = PasswordVisualTransformation()
        )

        Button(
            onClick = { signUp() },
            content = {Text("Login")},
            enabled = (userName.isReadyToSubmit() &&
                        password.isReadyToSubmit() &&
                        firstName.isReadyToSubmit() &&
                        lastName.isReadyToSubmit())
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun SignUpComponentPreview() {
    val testUsername = InputTextFieldStateHolder(false, "abc123", "Username")
    val testPassword = InputTextFieldStateHolder(true, "****", "Password")
    val testFirstname = InputTextFieldStateHolder(false, "Joe", "First name")
    val testLastname = InputTextFieldStateHolder(false, "Blogs", "Lastname")
    SignUp({Log.i("TODO", "TODO")},
                        testUsername,
                        testPassword,
                        testFirstname,
                        testLastname)
}

