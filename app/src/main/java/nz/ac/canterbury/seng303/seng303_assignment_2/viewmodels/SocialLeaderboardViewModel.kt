package nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import nz.ac.canterbury.seng303.seng303_assignment_2.AppDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.SocialLeaderboardScreen
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.repository.UserRepository
import nz.ac.canterbury.seng303.seng303_assignment_2.util.NotificationHelper

class SocialLeaderboardViewModel(
    private val userDao: UserDao,
    private val context: Context,
    val currentUserId: Int
) : ViewModel() {

    private val notificationHelper = NotificationHelper(context)

    private val _leaderboardList = MutableStateFlow<List<User>>(emptyList())
    val leaderboardList: StateFlow<List<User>> = _leaderboardList

//    val currentUser = leaderboardList.indexOfFirst { it.uid == currentUserID }

    fun checkLeaderboard(currentUserId: Int) {
        viewModelScope.launch {
//            val friendAbove = if (currentUserID > 0) leaderboardList[currentUserIndex - 1] else null

            val currentUser = userDao.searchByUserId(currentUserId)

            // if a friend exists above current user, send a notification
            /*friendAbove?.let { friend ->
                notificationHelper.showNotification(
                    context,
                    title = "Leaderboard Update",
                    content = "${friend.firstName} ${friend.lastName} just passed you on the leaderboard!"
                )
            }*/

            currentUser?.let { friend ->
                notificationHelper.showNotification(
                    context,
                    title = "Leaderboard Update",
                    content = "${friend[0].firstName} ${friend[0].lastName} just passed you on the leaderboard!"
                )
            }
        }
    }

    companion object {
        val CONTEXT = object : CreationExtras.Key<Context> {}
        val CURRENT_USER_ID = object : CreationExtras.Key<Int> {}

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = this[CONTEXT]!!
                val currentUserId = this[CURRENT_USER_ID]!!
                val userDao = AppDatabase.getInstance(context).userDao()
                SocialLeaderboardViewModel(userDao, context, currentUserId)
            }
        }
    }
}