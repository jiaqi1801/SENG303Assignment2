package nz.ac.canterbury.seng303.seng303_assignment_2

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignUpViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInPage
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.view.SignInComponent


class MainActivity : ComponentActivity() {
    private lateinit var locationPermission: LocationPermission
   fun loadSampleData(userRepository: UserRepository) {
        lifecycle.coroutineScope.launch {
            withContext(Dispatchers.IO) {
                userRepository.loadSampleData()
            }
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        locationPermission = LocationPermission.create(this)
        setContent {
            Seng303assignment2Theme {
                val context = LocalContext.current
                val navController = rememberNavController()
                val appDatabase = AppDatabase.getInstance(applicationContext)
                val userDao = appDatabase.userDao()
                val userRepository = UserRepository(Dispatchers.IO, userDao)
                loadSampleData(userRepository)
                val navBackStackEntry = navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry.value?.destination?.route

                val signInExtras = MutableCreationExtras().apply {
                    set(SignInViewModel.USER_REPOSITORY, userRepository)
                    set(SignInViewModel.NAV_CONTROLLER, navController)
                }

                val signUpExtras = MutableCreationExtras().apply {
                    set(SignUpViewModel.USER_REPOSITORY, userRepository)
                    set(SignUpViewModel.NAV_CONTROLLER, navController)
                }

                val signInViewModel: SignInViewModel = viewModel(
                    factory = SignInViewModel.Factory,
                    extras = signInExtras
                )

                val signUpViewModel: SignUpViewModel = viewModel(
                    factory = SignUpViewModel.Factory,
                    extras = signUpExtras
                )

                val friendViewModel: FriendViewModel = viewModel(
                    factory = FriendViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(FriendViewModel.CONTEXT, context)
                    }
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {

                        NavHost(navController = navController, startDestination = "FriendList") {
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(navController)
                            }
                            composable("SignIn") {
                                SignInPage(
                                    signIn = {signInViewModel.signIn()},
                                    signUp = {signUpViewModel.signUp()},
                                    signInUserName = signInViewModel.userName,
                                    signInPassword = signInViewModel.password,
                                    signUpUserName = signUpViewModel.userName,
                                    signUpPassword = signUpViewModel.password,
                                    firstName = signUpViewModel.firstName,
                                    lastName =  signUpViewModel.lastName
                                )
                            }
                            composable("FriendList") {
                                FriendListScreen(
                                    navController,
                                    1,
                                    friendViewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}