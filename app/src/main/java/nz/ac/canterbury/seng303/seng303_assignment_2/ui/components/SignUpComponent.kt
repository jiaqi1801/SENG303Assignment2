package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState


@Composable
fun SignUp(signUp: () -> Unit,
           userName: InputTextFieldStateHolder,
           password: InputTextFieldStateHolder,
           firstName: InputTextFieldStateHolder,
           lastName: InputTextFieldStateHolder
) {

    val ctx = LocalContext.current
    val scrollState = rememberScrollState()
    return Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(scrollState).padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(userName.textFieldValue,
            onValueChange = {it -> userName.updateTextField(it) },
            label = {Text(userName.labelText)},
            isError = userName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(userName.helperText)},
            placeholder = {Text(userName.placeHolderText)}
        )


        OutlinedTextField(firstName.textFieldValue,
            onValueChange = {it -> firstName.updateTextField(it) },
            label = {Text(firstName.labelText)},
            isError = firstName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(firstName.helperText)},
            placeholder = {Text(firstName.placeHolderText)}
        )

        OutlinedTextField(lastName.textFieldValue,
            onValueChange = {it -> lastName.updateTextField(it) },
            label = {Text(lastName.labelText)},
            isError = lastName.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(lastName.helperText)},
            placeholder = {Text(lastName.placeHolderText)},
        )

        OutlinedTextField(password.textFieldValue,
            onValueChange = {it -> password.updateTextField(it) },
            label = {Text(password.labelText)},
            isError = password.textFieldState == InputTextFieldState.INVALID,
            supportingText = {Text(password.helperText)},
            placeholder = {Text(password.placeHolderText)},
            visualTransformation = PasswordVisualTransformation()
        )

        Button(
            onClick = { signUp() },
            content = {Text(ctx.getString(R.string.signup))},
            enabled = (userName.isReadyToSubmit() &&
                        password.isReadyToSubmit() &&
                        firstName.isReadyToSubmit() &&
                        lastName.isReadyToSubmit()
                    )
        )
    }
}

