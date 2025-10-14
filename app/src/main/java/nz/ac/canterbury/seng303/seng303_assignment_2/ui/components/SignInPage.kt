package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignUpViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.R


enum class SignInPageTabs {
    SIGNIN_PAGE,
    SIGNUP_PAGE
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable


fun SignInPage(application: Application,
               userRepository: UserRepository,
               navController: NavController,
               snackbarHostState: SnackbarHostState) {
    var selectedTab by remember { mutableStateOf(SignInPageTabs.SIGNIN_PAGE) }

    val context = LocalContext.current
    val signInExtras = MutableCreationExtras().apply {
        set(SignInViewModel.USER_REPOSITORY, userRepository)
        set(SignInViewModel.NAV_CONTROLLER, navController)
        set(SignInViewModel.APPLICATION_KEY, application)
        set(SignInViewModel.SNACKBAR_HOST, snackbarHostState)

    }

    val signUpExtras = MutableCreationExtras().apply {
        set(SignUpViewModel.USER_REPOSITORY, userRepository)
        set(SignUpViewModel.NAV_CONTROLLER, navController)
        set(SignUpViewModel.APPLICATION_KEY, application)
        set(SignUpViewModel.SNACKBAR_HOST, snackbarHostState)

    }

    val signInViewModel: SignInViewModel = viewModel(
        factory = SignInViewModel.Factory,
        extras = signInExtras
    )

    val signUpViewModel: SignUpViewModel = viewModel(
        factory = SignUpViewModel.Factory,
        extras = signUpExtras
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = context.getString(R.string.welcome_to_walkman),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))
        PrimaryTabRow(
            selectedTabIndex = selectedTab.ordinal,

            ) {
            Tab(
                selectedTab == SignInPageTabs.SIGNIN_PAGE,
                onClick = {
                    selectedTab = SignInPageTabs.SIGNIN_PAGE
                },
                text = { Text(context.getString(R.string.signin)) })

            Tab(
                selectedTab == SignInPageTabs.SIGNUP_PAGE,
                onClick = {
                    selectedTab = SignInPageTabs.SIGNUP_PAGE
                },
                text = { Text(context.getString(R.string.signup)) })
        }

        when (selectedTab) {
            SignInPageTabs.SIGNIN_PAGE ->
                SignInComponent({signInViewModel.signIn()}, signInViewModel.userName, signInViewModel.password)

            SignInPageTabs.SIGNUP_PAGE ->
                SignUp({signUpViewModel.signUp()},
                    signUpViewModel.userName,
                    signUpViewModel.password,
                    signUpViewModel.firstName,
                    signUpViewModel.lastName)
        }
    }


}


