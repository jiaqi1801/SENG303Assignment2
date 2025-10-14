package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Pacman
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserProfileViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfile(
    viewModel: UserProfileViewModel,
    friendViewModel: FriendViewModel,
    settingsViewModel: SettingsViewModel,
    userSessionManager: UserSessionManager
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val userId = userSessionManager.getUserId()
    val friends by friendViewModel.friends.collectAsStateWithLifecycle()
    val selectedPacman by settingsViewModel.selectedPacman.collectAsStateWithLifecycle(
        initialValue = Pacman.defaultPacman()
    )
    val rank = remember { mutableStateOf(0) }

    LaunchedEffect(userId) {
        viewModel.loadUserProfile(userId)
        friendViewModel.loadFriendsRankedByDistance(userId)
        viewModel.getUserRank(userId) { fetchedRank ->
            rank.value = fetchedRank
        }
    }
    val scrollState = rememberScrollState()


    Column(
        modifier = Modifier
            .padding(16.dp).verticalScroll(scrollState)
    ) {
        uiState.user?.let { user ->
            UserCard(
                name = "${user.firstName} ${user.lastName}",
                username = user.userName,
                distance = user.distance,
                pacmanImg = selectedPacman.imageResource,
                leaderboardRank = rank.value
            )
            FriendsCard(friends = friends)
        }
    }
}


@Composable
fun UserCard(
    name: String,
    username: String,
    distance: Float,
    pacmanImg: Int,
    leaderboardRank: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        val ctx = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(pacmanImg),
                    contentDescription = LocalContext.current.getString(R.string.my_profile_picture),
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(
                        text = "@$username",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp)
                    )
                }
            }

            HorizontalDivider(
                color = Color.LightGray,
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${ctx.getString(R.string.total_distance_walked)} $distance",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${ctx.getString(R.string.leaderboard_ranking)}: $leaderboardRank",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun FriendsCard(friends: List<User>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        val ctx = LocalContext.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = ctx.getString(R.string.friends),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            HorizontalDivider(color = Color.LightGray, thickness = 1.dp)

            if (friends.isEmpty()) {
                Text(ctx.getString(R.string.no_friends), color = Color.Gray)
            } else {
                friends.forEachIndexed { index, friend ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${index + 1}. ${friend.firstName} ${friend.lastName}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${friend.distance} km",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}
