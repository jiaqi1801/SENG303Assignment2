package nz.ac.canterbury.seng303.seng303_assignment_2

import android.Manifest
import android.os.Build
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.app.AppOpsManagerCompat
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.FusedLocationProviderClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SignUpViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInPage
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.FriendListScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.Settings
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.SocialLeaderboardScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.util.scheduleDailyReset
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission

import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SocialLeaderboardViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.GamePlayViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SettingsViewModel

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission
    private lateinit var fusedLocationProvider: FusedLocationProviderClient


    data class NavItem(
        val label: String,
        val icon: ImageVector,
        val route: String
    )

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
            val appDatabase = AppDatabase.getInstance(applicationContext)

            val userDao = appDatabase.userDao()

            val userRepository = UserRepository(Dispatchers.IO, userDao)

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory,
                extras = MutableCreationExtras().apply {
                    set(SettingsViewModel.USER_REPOSITORY, userRepository)
                }
            )
            Seng303assignment2Theme(settingsViewModel.isDarkMode) {
                val context = LocalContext.current
                val navController = rememberNavController()
                loadSampleData(userRepository, appDatabase)
                val navBackStackEntry = navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry.value?.destination?.route
                val currentUserId by remember {mutableIntStateOf(UserSessionManager(context).getUserId() ?: -1)}
                val snackbarHostState = remember { SnackbarHostState() }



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



                LaunchedEffect(Unit) {
                    loadSampleData(userRepository, appDatabase)
                    settingsViewModel.getPreferences(currentUserId)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = {SnackbarHost(hostState = snackbarHostState) },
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
                        NavHost(navController = navController, startDestination = "SignIn") {
                            composable("FriendList") {
                                FriendListScreen(navController, currentUserId, friendViewModel)
                            }
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(
                                    navController,
                                    socialLeaderboardViewModel,
                                    currentUserId
                                )
                            }
                            composable("UserProfile") {
                                userProfileViewModel.loadUserProfile(currentUserId)
                                UserProfile(navController,
                                            userProfileViewModel)
                            }
                            composable("SignIn") {
                                SignInPage(application,
                                            userRepository,
                                            navController,
                                            snackbarHostState,


                                )

                            }
                            composable("Settings") {
                                Settings(settingsViewModel, navController, currentUserId)
                            }
                            composable("GamePlay") {
                                GamePlay(
                                    locationPermission,
                                    fusedLocationProvider,
                                    gamePlayViewModel,
                                    settingsViewModel,
                                    currentUserId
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