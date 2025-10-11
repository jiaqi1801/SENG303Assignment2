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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.components.SignInComponent
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.scheduleDailyReset
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SocialLeaderboardViewModel
import kotlin.math.sign
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.GamePlayViewModel

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission
    private lateinit var fusedLocationProvider: FusedLocationProviderClient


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

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {

                        NavHost(navController = navController, startDestination = "Leaderboard") {
                            composable("Leaderboard") {
                                SocialLeaderboardScreen(navController, socialLeaderboardViewModel)
                            }
                            composable("SignIn") {
                                SignInComponent(
                                    signInViewModel.userName,
                                    { signInViewModel.updateUserName(it) },
                                    signInViewModel.password,
                                    { signInViewModel.updatePassword(it) },
                                    submitAccountForm = { signInViewModel.submitForm() }
                                )
                            }
                            composable("GamePlay") {
                                GamePlay(
                                    locationPermission,
                                    fusedLocationProvider,
                                    gamePlayViewModel
                                )
                            }
                            composable("FriendList") {
                                FriendListScreen(
                                    navController,
                                    4,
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