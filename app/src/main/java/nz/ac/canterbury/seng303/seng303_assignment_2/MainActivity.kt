package nz.ac.canterbury.seng303.seng303_assignment_2

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.FriendListScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.Settings
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.SocialLeaderboardScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInPage
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.util.scheduleDailyReset
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.GamePlayViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SettingsViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SocialLeaderboardViewModel

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission
    private lateinit var fusedLocationProvider: FusedLocationProviderClient

    data class NavItem(
        val label: String,
        val icon: ImageVector,
        val route: String
    )

    suspend fun loadSampleData(userRepository: UserRepository) {
        withContext(Dispatchers.IO) {
            userRepository.loadSampleData()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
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
            val friendDao = appDatabase.friendDao()
            val userSessionManager = UserSessionManager(application)

            val userRepository = UserRepository(Dispatchers.IO, userDao, friendDao)

            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory,
                extras = MutableCreationExtras().apply {
                    set(SettingsViewModel.USER_REPOSITORY, userRepository)
                    set(SettingsViewModel.SESSION, userSessionManager)
                }
            )
            Seng303assignment2Theme(settingsViewModel.isDarkMode) {
                val context = LocalContext.current
                val navController = rememberNavController()
                val currentUserId by remember {
                    mutableIntStateOf(
                        UserSessionManager(context).getUserId()
                    )
                }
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
                    loadSampleData(userRepository)
                    settingsViewModel.getPreferences(currentUserId)
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentScreen = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        if (currentScreen != "GamePlay") {
                            TopAppBar(
                                title = {
                                    val title = when (currentScreen) {
                                        "UserProfile" -> context.getString(R.string.my_profile)
                                        "FriendList" -> context.getString(R.string.friends)
                                        "Leaderboard" -> context.getString(R.string.leaderboard)
                                        "Settings" -> context.getString(R.string.my_settings)
                                        "SignIn" -> context.getString(R.string.login)
                                        else -> ""
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                actions = {
                                    when (currentScreen) {
                                        "UserProfile" -> {
                                            IconButton(onClick = { navController.navigate("Settings") }) {
                                                Icon(
                                                    imageVector = Icons.Default.Settings,
                                                    contentDescription = context.getString(R.string.my_settings),
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                        else -> ""
                                    }
                                }

                            )
                        }
                    },
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentScreen = navBackStackEntry?.destination?.route

                        if (currentScreen != "SignIn") {
                            NavigationBar {
                                val navItems = listOf(
                                    NavItem("Profile", Icons.Default.AccountCircle, "UserProfile"),
                                    NavItem("Game", Icons.Default.DirectionsRun, "GamePlay"),
                                    NavItem("Friends", Icons.Default.Group, "FriendList"),
                                    NavItem("Leaderboard", Icons.Default.Leaderboard, "Leaderboard")
                                )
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
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(navController = navController, startDestination = "SignIn") {
                            composable("FriendList") {
                                FriendListScreen(currentUserId, friendViewModel)
                            }
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(
                                    socialLeaderboardViewModel,
                                    userSessionManager
                                )
                            }
                            composable("UserProfile") {
                                UserProfile(
                                    userProfileViewModel,
                                    friendViewModel,
                                    settingsViewModel,
                                    userSessionManager
                                )
                            }
                            composable("SignIn") {
                                SignInPage(
                                    application,
                                    userRepository,
                                    navController,
                                    snackbarHostState
                                    )
                            }
                            composable("Settings") {
                                Settings(settingsViewModel,
                                    navController,
                                    userSessionManager,
                                    userSessionManager.getUserId())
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
                        }
                    }
                }
            }
        }
    }
}