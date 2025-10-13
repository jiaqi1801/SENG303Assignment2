package nz.ac.canterbury.seng303.seng303_assignment_2.ui.components

import InputTextFieldStateHolder
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.rememberNavController
import com.google.gson.internal.Primitives
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.view.SignInComponent


enum class SignInPageTabs {
    SIGNIN_PAGE,
    SIGNUP_PAGE
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable


fun SignInPage(signIn: () -> Unit,
               signUp: () -> Unit,
               signInUserName: InputTextFieldStateHolder,
               signInPassword: InputTextFieldStateHolder,
               signUpUserName: InputTextFieldStateHolder,
               signUpPassword: InputTextFieldStateHolder,
               firstName: InputTextFieldStateHolder,
               lastName: InputTextFieldStateHolder) {
    var selectedTab by remember { mutableStateOf(SignInPageTabs.SIGNIN_PAGE) }
    Column() {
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
                SignInComponent(signIn, signInUserName, signInPassword)

            SignInPageTabs.SIGNUP_PAGE ->
                SignUp(signUp, signUpUserName, signUpPassword, firstName, lastName)
        }
    }


}

@Preview(showBackground = true, widthDp = 400, heightDp = 800)
@Composable
fun SignInComponentPreview() {
    val testSignInUsername = InputTextFieldStateHolder(false, "abc123", "Username")
    val testSignInPassword = InputTextFieldStateHolder(true, "****", "Password")
    val testSignUpUsername = InputTextFieldStateHolder(false, "abc123", "Username")
    val testSignUpPassword = InputTextFieldStateHolder(true, "****", "Password")
    val testFirstname = InputTextFieldStateHolder(false, "Joe", "First name")
    val testLastname = InputTextFieldStateHolder(false, "Blogs", "Lastname")

    SignInPage({Log.i("TODO", "TODO")},
        {Log.i("SIGN_UP", "TEST_SUCCESS")},
                    testSignInUsername,
                    testSignInPassword,
                    testSignUpUsername,
                    testSignUpPassword,
                    testFirstname,
                    testLastname
    )
}

