package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.AppDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.FriendDao
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.SignInViewModel
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository

class FriendViewModel(private val userDao: UserDao, private val friendDao: FriendDao) : ViewModel() {
    private val _searchResults = MutableStateFlow<List<User>>(emptyList())
    val searchResults: StateFlow<List<User>> = _searchResults
    private val _friends = MutableStateFlow<List<User>>(emptyList())
    val friends: StateFlow<List<User>> = _friends

    fun searchUsers(query: Int, currentUserId: Int) {
        viewModelScope.launch {
            val results = userDao.searchByUserId(query)
                .filter { it.uid != currentUserId }
            _searchResults.value = results
        }
    }


    fun loadFriends(currentUserId: Int) {
        viewModelScope.launch {
            _friends.value = friendDao.getFriendsByUserId(currentUserId)
        }
    }

    suspend fun getFriendship(currentUserId: Int, otherUserId: Int): Friend? {
        return friendDao.getFriendStatus(currentUserId, otherUserId)
    }

    fun sendFriendRequest(currentUserId: Int, otherUserId: Int) {
        viewModelScope.launch {
            friendDao.addFriend(Friend(currentUserId, otherUserId, 1, currentUserId))
            updateTheUi(currentUserId)
        }
    }

    fun acceptFriendRequest(currentUserId: Int, otherUserId: Int) {
        viewModelScope.launch {
            val relation = friendDao.getFriendStatus(currentUserId, otherUserId)
            relation?.let {
                friendDao.removeFriend(it)
                friendDao.addFriend(Friend(currentUserId, otherUserId, 2, null))
                friendDao.addFriend(Friend(otherUserId, currentUserId, 2, null))
            }
            updateTheUi(currentUserId)
        }
    }

    fun removeFriend(currentUserId: Int, otherUserId: Int) {
        viewModelScope.launch {
            friendDao.removeFriendship(currentUserId, otherUserId)
            updateTheUi(currentUserId)
        }
    }

    fun unsendFriendRequest(currentUserId: Int, otherUserId: Int) {
        viewModelScope.launch {
            val relation = friendDao.getFriendStatus(currentUserId, otherUserId)
            relation?.let { friendDao.removeFriend(it) }
            updateTheUi(currentUserId)
        }
    }

    private suspend fun updateTheUi(currentUserId: Int) {
        _friends.value = friendDao.getFriendsByUserId(currentUserId)
        _searchResults.value = _searchResults.value.toList()
    }

    companion object {
        val CONTEXT = object : CreationExtras.Key<android.content.Context> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = this[CONTEXT]!!
                val userDao = AppDatabase.getInstance(context).userDao()
                val friendDao = AppDatabase.getInstance(context).friendDao()
                FriendViewModel(userDao, friendDao)
            }
        }
    }
}