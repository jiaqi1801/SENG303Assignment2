package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.FriendViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendListScreen(
    currentUserId: Int,
    friendViewModel: FriendViewModel
) {
    val textFieldState = rememberTextFieldState()
    val searchResults by friendViewModel.searchResults.collectAsState()
    val ctx = LocalContext.current
    val friends by friendViewModel.friends.collectAsState()
    val currentUserId = remember { UserSessionManager(ctx.applicationContext).getUserId() }

    LaunchedEffect(currentUserId) {
        friendViewModel.refreshState()
        friendViewModel.loadFriends(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ctx.getString(R.string.friends),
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
            LazyColumn {
                item {
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxWidth()
                            .heightIn(min = 56.dp, max = 200.dp)
                    ) {
                        SimpleSearchBar(
                            textFieldState = textFieldState,
                            onSearch = { queryId ->
                                friendViewModel.searchUsers(queryId, currentUserId)
                            },
                            searchResults = searchResults,
                            friendViewModel = friendViewModel,
                            currentUserId = currentUserId,
                            ctx = ctx
                        )
                    }
                }

                items (
                    items = friends.sortedByDescending { it.uid }
                ) { friend ->
                    FriendItem(friend)
                    HorizontalDivider()
                }

                item {
                    IncomingRequestsSection(
                        friendViewModel = friendViewModel,
                        currentUserId = currentUserId,
                        ctx = ctx
                    )
                }
            }
        }
    )
}

@Composable
fun FriendItem(
    friend: User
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
                text = "${friend.firstName} ${friend.lastName}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "@${friend.userName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            /*maybe also add in distance of friend's*/
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSearchBar(
    textFieldState: TextFieldState,
    onSearch: (String) -> Unit,
    searchResults: List<User>,
    friendViewModel: FriendViewModel,
    currentUserId: Int,
    modifier: Modifier = Modifier,
    ctx: Context
) {
    // Controls expansion state of the search bar
    var expanded by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier
            .fillMaxWidth()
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
                        val input = textFieldState.text.toString().trim()
                        if (!input.isEmpty()) {
                            onSearch(input)
                            expanded = false
                        }
                    },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text(ctx.getString(R.string.search_by_username)) },
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
            ) {
                items(searchResults) { result ->
                    var friendStatus by remember { mutableStateOf<Friend?>(null) }
                    LaunchedEffect(result.uid) {
                        friendStatus = friendViewModel.getFriendship(currentUserId, result.uid)
                    }

                    ListItem(
                        headlineContent = { Text("${result.firstName} ${result.lastName}") },
                        supportingContent = { Text(ctx.getString(R.string.username, result.userName)) },
                        trailingContent = {
                            val label: String

                            if (friendStatus == null || friendStatus!!.status == 0) {
                                label = ctx.getString(R.string.send_friend_request)
                            } else if (friendStatus!!.status == 1 && friendStatus!!.senderId == currentUserId) {
                                label = ctx.getString(R.string.unsend_friend_request)
                            } else if (friendStatus!!.status == 1 && friendStatus!!.senderId != currentUserId) {
                                label = ctx.getString(R.string.accept_friend_request)
                            } else if (friendStatus!!.status == 2) {
                                label = ctx.getString(R.string.remove_friend)
                            } else {
                                label = ctx.getString(R.string.send_friend_request)
                            }

                            Button(onClick = {
                                if (label == ctx.getString(R.string.send_friend_request)) {
                                    friendViewModel.sendFriendRequest(currentUserId, result.uid)
                                } else if (label == ctx.getString(R.string.unsend_friend_request)) {
                                    friendViewModel.unsendFriendRequest(currentUserId, result.uid)
                                } else if (label == ctx.getString(R.string.accept_friend_request)) {
                                    friendViewModel.acceptFriendRequest(currentUserId, result.uid)
                                } else if (label == ctx.getString(R.string.remove_friend)) {
                                    friendViewModel.removeFriend(currentUserId, result.uid)
                                }

                                coroutineScope.launch {
                                    delay(150)
                                    friendStatus = friendViewModel.getFriendship(currentUserId, result.uid)
                                }
                            }) {
                                Text(label)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun IncomingRequestsSection(
    friendViewModel: FriendViewModel,
    currentUserId: Int,
    ctx: Context
) {
    val incomingRequests by friendViewModel.incomingRequests.collectAsState()

    LaunchedEffect(currentUserId) {
        friendViewModel.loadIncomingRequests(currentUserId)
    }

    if (incomingRequests.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                // nees string resource
                text = "INCOMING",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            incomingRequests.forEach { requester ->
                ListItem(
                    headlineContent = {
                        Text("${requester.firstName} ${requester.lastName}")
                    },
                    supportingContent = {
                        Text(ctx.getString(R.string.username, requester.userName))
                    },
                    trailingContent = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = {
                                friendViewModel.acceptFriendRequest(currentUserId, requester.uid)
                            }) {
                                // need string resource
                                Text("Accept")
                            }

                            Button(onClick = {
                                friendViewModel.declineFriendRequest(currentUserId, requester.uid)
                            }) {
                                // need string resource
                                Text("Decline")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
