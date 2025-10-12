package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel

@Composable
fun SignUpScreen(
    signInViewModel: SignInViewModel
) {
    val firstName = signInViewModel.firstName
    val lastName = signInViewModel.lastName
    val username = signInViewModel.userName
    val password = signInViewModel.password
    val usernameError = signInViewModel.usernameError
    val passwordError = signInViewModel.passwordError
    val firstNameError = signInViewModel.firstNameError
    val lastNameError = signInViewModel. lastNameError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Walkman",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = firstName,
            onValueChange = { signInViewModel.updateFirstName(it) },
            label = { Text("First Name") },
            isError = firstNameError != null,
            supportingText = { firstNameError?.let { Text(it, color = Color.Red) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = lastName,
            onValueChange = { signInViewModel.updateLastName(it) },
            label = { Text("Last Name") },
            isError = lastNameError != null,
            supportingText = { lastNameError?.let { Text(it, color = Color.Red) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { signInViewModel.updateUserName(it) },
            label = { Text("Username") },
            isError = usernameError != null,
            supportingText = { usernameError?.let { Text(it, color = Color.Red) } },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { signInViewModel.updatePassword(it) },
            label = { Text("Password") },
            isError = passwordError != null,
            supportingText = { passwordError?.let { Text(it, color = Color.Red) } },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { signInViewModel.submitRegistration() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sign Up")
        }
    }
}