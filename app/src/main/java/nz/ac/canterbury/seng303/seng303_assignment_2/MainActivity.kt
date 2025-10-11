package nz.ac.canterbury.seng303.seng303_assignment_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.view.SignInComponent
import kotlin.math.sign
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission

   fun loadSampleData(userRepository: UserRepository, appDatabase: AppDatabase) {
        lifecycle.coroutineScope.launch {
            withContext(Dispatchers.IO) {
                userRepository.loadSampleData()
            }
            val friendDao = appDatabase.friendDao()
//            friendDao.deleteAll() // uncomment these 2 lines to refresh database. Leave commented otherwise
//            friendDao.insertAll(*nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend.getSampleData().toTypedArray())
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
                loadSampleData(userRepository, appDatabase)
                val navBackStackEntry = navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry.value?.destination?.route

                val extras = MutableCreationExtras().apply {
                    set(SignInViewModel.USER_REPOSITORY, userRepository)
                    set(SignInViewModel.NAV_CONTROLLER, navController)
                }

                val signInViewModel: SignInViewModel = viewModel(
                    factory = SignInViewModel.Factory,
                    extras = extras
                )

                val friendViewModel: FriendViewModel = viewModel(
                    factory = FriendViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(FriendViewModel.CONTEXT, context)
                    }
                )

                val userProfileViewModel: UserProfileViewModel = viewModel(
                    factory = UserProfileViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(UserProfileViewModel.USER_REPOSITORY, userRepository)
                    }
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {

                        NavHost(navController = navController, startDestination = "FriendList") {
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(navController)
                            }
                            composable("SignIn") {
                                SignInComponent(signInViewModel.userName,
                                    {signInViewModel.updateUserName(it)},
                                    signInViewModel.password,
                                    {signInViewModel.updatePassword(it)},
                                    submitAccountForm = { signInViewModel.submitForm()}
                                )
                            }
                            composable("FriendList") {
                                FriendListScreen(
                                    navController,
                                    2,
                                    friendViewModel
                                )
                            }
                            composable("UserProfile") {
                                UserProfile(viewModel = userProfileViewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}