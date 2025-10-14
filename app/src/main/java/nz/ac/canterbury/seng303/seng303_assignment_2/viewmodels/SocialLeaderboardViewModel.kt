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
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.FriendDao
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.NotificationHelper
import java.util.Calendar

class SocialLeaderboardViewModel(
    private val userDao: UserDao,
    private val friendDao: FriendDao,
    private val context: Context,
    val currentUserId: Int
) : ViewModel() {
    private val _timeLeft = MutableStateFlow("")
    val timeLeft: StateFlow<String> = _timeLeft
    private val notificationHelper = NotificationHelper(context)
    private val _leaderboardList = MutableStateFlow<List<User>>(emptyList())
    val leaderboardList: StateFlow<List<User>> = _leaderboardList

    private val _userRank = MutableStateFlow<Int>(-1)
    val userRank: StateFlow<Int> = _userRank

    val currentUser: User?
        get() = _leaderboardList.value.find { it.uid == currentUserId }

    // call this function when add new friends or update distance, and also when leaderboard resets
    fun updateLeaderboard() {
        viewModelScope.launch {
            val leaderboard = friendDao.getFriendsByUserId(currentUserId).sortedByDescending { it.distance }
            _leaderboardList.value = leaderboard
        }
    }

    fun checkLeaderboard(currentUserId: Int?) {
        viewModelScope.launch {
            val leaderboard = _leaderboardList.value

            val userCurrentIndexOnLeaderboard = leaderboard.indexOfFirst { it.uid == currentUserId }

            _userRank.value = userCurrentIndexOnLeaderboard + 1

            if (userCurrentIndexOnLeaderboard > 0) { // if user is not the first
                val friendAbove = leaderboard[userCurrentIndexOnLeaderboard - 1]

                friendAbove?.let { friend ->
                    notificationHelper.showNotification(
                        context,
                        title = "Leaderboard Update",
                        content = "${friend.firstName} ${friend.lastName} just passed you on the leaderboard!"
                    )
                }
            }
        }
    }

    fun startCountdownToMidnight() {
        viewModelScope.launch {
            while (true) {
                val now = Calendar.getInstance()
                val midnight = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    add(Calendar.DAY_OF_MONTH, 1)
                }

                val diff = midnight.timeInMillis - now.timeInMillis
                val hours = diff / (1000 * 60 * 60)
                val minutes = (diff / (1000 * 60)) % 60
                val seconds = (diff / 1000) % 60

                _timeLeft.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                kotlinx.coroutines.delay(1000) // update every second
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
                val friendDao = AppDatabase.getInstance(context).friendDao()
                SocialLeaderboardViewModel(userDao, friendDao, context, currentUserId)
            }
        }
    }
}