package nz.ac.canterbury.seng303.seng303_assignment_2

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel

@Composable
fun FriendListScreen(navController: NavController, currentUserId: Int, friendViewModel: FriendViewModel) {
    val textFieldState = rememberTextFieldState()
    val searchResults by friendViewModel.searchResults.collectAsState()

    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val friendDao = db.friendDao()
    var friends by remember { mutableStateOf<List<Friend>>(emptyList()) }

    LaunchedEffect(currentUserId) {
        friends = friendDao.getFriends(currentUserId)
    }

    LazyColumn {
        item {
            Text(
                text = "Friends",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp),
            )
            HorizontalDivider()
        }

        item {
            SimpleSearchBar(
                textFieldState = textFieldState,
                onSearch = { queryId ->
                    friendViewModel.searchUsers(queryId, currentUserId)
                },
                searchResults = searchResults,
                currentUserId = currentUserId,
                onUserClick = {

                }
            )
        }

        items (
            items = friends.sortedByDescending { it.uid }
        ) { friend ->
            FriendItem(navController, friend)
            HorizontalDivider()
        }
    }

}

@Composable
fun FriendItem(
    navController: NavController,
    friend: Friend
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxWidth()
        ) {
            Text(
                text = friend.fid.toString(),
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            /*maybe also add in distance of friend's*/
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSearchBar(
    textFieldState: TextFieldState,
    onSearch: (Int) -> Unit,
    searchResults: List<User>,
    currentUserId: Int,
    onUserClick: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    // Controls expansion state of the search bar
    var expanded by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            inputField = {
                SearchBarDefaults.InputField(
                    query = textFieldState.text.toString(),
                    onQueryChange = { textFieldState.edit { replace(0, length, it) } },
                    onSearch = {
                        val input = textFieldState.text.toString().toIntOrNull()
                        if (input != null) {
                            onSearch(input)
                            expanded = true
                        }
                    },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text("Search by User ID") }
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                searchResults
                    .filter { it.uid != currentUserId }
                    .forEach { user ->
                    ListItem(
                        headlineContent = { Text("${user.firstName} ${user.lastName}") },
                        supportingContent = { Text("User ID: ${user.uid}") },
                        modifier = Modifier
                            .clickable {
                                onUserClick(user)
                                expanded = false
                            }
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}