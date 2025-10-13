package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState
import kotlin.math.sign


@Composable
fun SignInComponent(signIn: () -> Unit,
                    userName: InputTextFieldStateHolder,
                    password: InputTextFieldStateHolder) {

    return Column () {
                OutlinedTextField(userName.textFieldValue,
                    onValueChange = {it -> userName.updateTextField(it) },
                    label = {Text(userName.labelText)},
                    isError = userName.textFieldState == InputTextFieldState.INVALID,
                    supportingText = {Text(userName.helperText)},
                    placeholder = {Text(userName.placeHolderText)}
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(password.textFieldValue,
                    onValueChange = {it -> password.updateTextField(it) },
                    label = {Text(password.labelText)},
                    isError = password.textFieldState == InputTextFieldState.INVALID,
                    supportingText = {Text(password.helperText)},
                    placeholder = {Text(password.placeHolderText)},
                    visualTransformation = PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(12.dp))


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



