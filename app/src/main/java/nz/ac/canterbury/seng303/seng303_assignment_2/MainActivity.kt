package nz.ac.canterbury.seng303.seng303_assignment_2

import android.Manifest
import android.os.Build
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignUpViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInPage
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.FriendListScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.Settings
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.SignUpScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.SocialLeaderboardScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInComponent
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.util.scheduleDailyReset
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.view.SignInComponent

import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SocialLeaderboardViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.GamePlayViewModel

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission
    private lateinit var fusedLocationProvider: FusedLocationProviderClient

    data class NavItem(
        val label: String,
        val icon: ImageVector,
        val route: String
    )

    fun loadSampleData(userRepository: UserRepository, appDatabase: AppDatabase) {
   fun loadSampleData(userRepository: UserRepository) {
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

        scheduleDailyReset(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0
            )
        }

        locationPermission = LocationPermission.create(this)
        fusedLocationProvider = LocationServices.getFusedLocationProviderClient(this)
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
                val currentUserId = UserSessionManager(context).getUserId()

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

                val socialLeaderboardViewModel: SocialLeaderboardViewModel = viewModel(
                    factory = SocialLeaderboardViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(SocialLeaderboardViewModel.CONTEXT, context)
                        set(SocialLeaderboardViewModel.CURRENT_USER_ID, 1) // have not set yet
                    }
                )

                val userProfileViewModel: UserProfileViewModel = viewModel(
                    factory = UserProfileViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(UserProfileViewModel.USER_REPOSITORY, userRepository)
                    }
                )

                val gamePlayViewModel: GamePlayViewModel = viewModel(
                    factory = GamePlayViewModel.Factory,
                    extras = MutableCreationExtras().apply {
                        set(GamePlayViewModel.USER_REPOSITORY, userRepository)
                    }
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            val navItems = listOf(
                                NavItem("Profile", Icons.Default.AccountCircle, "UserProfile"),
                                NavItem("Game", Icons.Default.DirectionsRun, "GamePlay"),
                                NavItem("Friends", Icons.Default.Group, "FriendList"),
                                NavItem("Leaderboard", Icons.Default.Leaderboard, "Leaderboard")
                            )

                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentScreen = navBackStackEntry?.destination?.route

                            for (i in navItems) {
                                NavigationBarItem(
                                    selected = currentScreen == i.route,
                                    onClick = {
                                        if (currentScreen != i.route) {
                                            navController.navigate(i.route)
                                        }
                                    },
                                    icon = { Icon(i.icon, contentDescription = i.label) },
                                    label = { Text(i.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(navController = navController, startDestination = "SignUp") {
                            composable("SignUp") {
                                SignUpScreen(signInViewModel)
                            }
                            composable("FriendList") {
                                FriendListScreen(navController, 1, friendViewModel)
                            }
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(navController, socialLeaderboardViewModel, currentUserId)
                            }
                            composable("UserProfile") {
                                UserProfile(navController, userProfileViewModel)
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
                                SignInComponent(
                                    signInViewModel.userName,
                                    { signInViewModel.updateUserName(it) },
                                    signInViewModel.password,
                                    { signInViewModel.updatePassword(it) },
                                    submitAccountForm = { signInViewModel.submitForm() }
                                )
                            }
                            composable("Settings") {
                                Settings()
                            }
                            composable("GamePlay") {
                                GamePlay(
                                    locationPermission,
                                    fusedLocationProvider,
                                    gamePlayViewModel,
                                    1
                                )
                            }
                            composable("FriendList") {
                                FriendListScreen(
                                    navController,
                                    4,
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