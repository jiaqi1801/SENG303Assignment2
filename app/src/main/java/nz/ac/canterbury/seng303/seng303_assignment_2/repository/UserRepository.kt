package nz.ac.canterbury.seng303.seng303_assignment_2.repository

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.FriendDao
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserPreferences
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.UserProfile
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserCredentials
import nz.ac.canterbury.seng303.seng303_assignment_2.util.comparePassword
import nz.ac.canterbury.seng303.seng303_assignment_2.util.generateHash
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UserRepository(
    private val defaultContext: CoroutineContext,
    private val userDao: UserDao,
    private val friendDao: FriendDao
) {
    suspend fun validateHashedPassword(userName: String, plainTextPassword: String): Boolean {
        return withContext(coroutineContext) {
            val userCredentials = userDao.getUserStoredCredentials(userName)
            val extractedCredential = userCredentials.getOrElse(0, {it -> UserCredentials.getNullCredential()})
            if (!extractedCredential.isNullCredential()) {
                comparePassword(plainTextPassword, extractedCredential)
            } else {
                false
            }
        }
    }

    suspend fun userInDb(userName: String): Boolean {
        return withContext(defaultContext) {
            userDao.getUserStoredCredentials(userName).size == 1
        }
    }

    suspend fun loadSampleData() {
        withContext(defaultContext) {
            val sampleUsers = User.getSampleData()
            userDao.deleteAll()
            userDao.insertAll(*sampleUsers.toTypedArray())
        }
    }

    suspend fun registerUser(username: String, password: String, firstName: String, lastName: String) : User {
        val usernameExisted = userDao.isUsernameTaken(username)
        if (usernameExisted > 0) {
            throw Exception("Username already exists")
        }

        val hashed = generateHash(password)
        val newUser = User(
            userName = username,
            firstName = firstName,
            lastName = lastName,
            hashedPassword = hashed.hashedPassword,
            salt = hashed.salt,
            description = "",
            distance = 0F,
            points = 0
        )
        userDao.addUser(newUser)
        return newUser
    }

    suspend fun getUserRank(userId: Int): Int {
        val leaderboard = userDao.getLeaderboard()
        val rank = leaderboard.indexOfFirst { it.uid == userId } + 1
        return if (rank > 0) rank else -1
    }

    suspend fun getUserByUserName(username: String): User {
        return withContext(defaultContext) {
            userDao.getUserByUsername(username).getOrElse(0, {it -> User.getNullUser()})
        }

    }

    suspend fun updateDistance(userId: Int, distance: Float) {
        userDao.updateDistance(userId, distance)
    }

    suspend fun getDistance(userId: Int): Float {
        return userDao.getDistanceByUserId(userId)
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserByUserId(userId)
    }

    suspend fun getPoints(userId: Int): Int {
        return userDao.getPointsByUser(userId)
    }

    suspend fun updatePoints(userId: Int, points: Int) {
        userDao.updatePoints(userId, points)
    }

    suspend fun getPreferences(userId: Int): UserPreferences? {
        return withContext(defaultContext) {
            userDao.getPreferencesByUser(userId)
        }
    }

    suspend fun updatePreferences(userId: Int, preferences: UserPreferences) {
        withContext(defaultContext) {
            val user = userDao.getUserByUserId(userId)
            if (user != null) {
                val updatedUser = user.copy(preferences = preferences)
                userDao.updateUser(updatedUser)
            }
        }
    }
}