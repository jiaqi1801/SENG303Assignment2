package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.seng303_assignment_2.AppDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SocialLeaderboardViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialLeaderboardScreen(
    socialLeaderboardViewModel: SocialLeaderboardViewModel,
    userSessionManager: UserSessionManager
) {
    val context = LocalContext.current
    val db = AppDatabase.Companion.getInstance(context)
    val userDao = db.userDao()
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    val usersOnLeaderboardList by socialLeaderboardViewModel.leaderboardList.collectAsState(initial = emptyList()) // check on this, change to users if not working
    val timeleft by socialLeaderboardViewModel.timeLeft.collectAsState()
    var currentUserId = userSessionManager.getUserId()

    LaunchedEffect(Unit) {
        currentUserId = userSessionManager.getUserId()
        users = userDao.getLeaderboard()
        socialLeaderboardViewModel.updateLeaderboard(currentUserId)
        socialLeaderboardViewModel.checkLeaderboard(currentUserId)
        socialLeaderboardViewModel.startCountdownToMidnight()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column (
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = context.getString(R.string.leaderboard),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${context.getString(R.string.reset_in) + " "}$timeleft",
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        content = { innerPadding ->
            LazyColumn (
                modifier = Modifier
                    .padding(innerPadding)
            ) {
                var rank = 1
                items(users) { user ->
                    val isCurrentUser = user.uid == currentUserId
                    UserItem(rank, user, isCurrentUser)
                    HorizontalDivider()
                    rank++
                }
            }
        }
    )
}

@Composable
fun UserItem(
    rank: Int,
    user: User,
    isCurrentUser: Boolean
) {
    val ctx = LocalContext.current
    val backgroundColor = if (isCurrentUser) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
    } else {
        Color.Transparent
    }
    val textColor = if (isCurrentUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium.copy(color = textColor)
            )
            Column {
                Text(
                    text = if (isCurrentUser) {
                        "${user.firstName} ${user.lastName} ${ctx.getString(R.string.self_reference)}"
                    } else {
                        "${user.firstName} ${user.lastName}"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(color = textColor)
                )
                Text(
                    text = "@${user.userName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCurrentUser) {
                        textColor
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
        Text(
            text = "${user.distance} m",
            style = MaterialTheme.typography.bodyMedium.copy(color = textColor)
        )
    }
}