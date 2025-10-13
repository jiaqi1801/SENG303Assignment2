package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState
import kotlin.math.sign


@Composable
fun SignInComponent(signIn: () -> Unit,
                    userName: InputTextFieldStateHolder,
                    password: InputTextFieldStateHolder) {

    return Column () {
                TextField(userName.textFieldValue,
                    onValueChange = {it -> userName.updateTextField(it) },
                    label = {Text(userName.labelText)},
                    isError = userName.textFieldState == InputTextFieldState.INVALID,
                    supportingText = {Text(userName.helperText)},
                    placeholder = {Text(userName.placeHolderText)}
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
                    onClick = { signIn() },
                    content = {Text("Login")},
                    enabled = (userName.isReadyToSubmit() &&
                                password.isReadyToSubmit()
                            )
                )
        }
}




@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun SignInComponentPreview() {
    val testUsername = InputTextFieldStateHolder(false,
        "abc123",
        "Username"
    )

    val testPassword = InputTextFieldStateHolder(true,
        "****",
        "Password"
    )

    SignInComponent({ Log.i("USER_LOGIN","Submit")},
        testUsername,
        testPassword
    )

}



