package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import android.app.Application
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryTabRow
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.rememberNavController
import com.google.gson.internal.Primitives
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignUpViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository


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
            text = "Welcome to Walkman",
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
                text = { Text("Sign-in") })

            Tab(
                selectedTab == SignInPageTabs.SIGNUP_PAGE,
                onClick = {
                    selectedTab = SignInPageTabs.SIGNUP_PAGE
                },
                text = { Text("Sign-up") })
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


