package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState


@Composable
fun SignInComponent(signIn: () -> Unit,
                    userName: InputTextFieldStateHolder,
                    password: InputTextFieldStateHolder) {
    val ctx = LocalContext.current
    val scrollState = rememberScrollState()

    return Column (
        modifier = Modifier.fillMaxWidth().verticalScroll(scrollState),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                    content = {Text(ctx.getString(R.string.login))},
                    enabled = (userName.isReadyToSubmit() &&
                                password.isReadyToSubmit()
                            )
                )
        }
}





