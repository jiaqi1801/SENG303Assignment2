package nz.ac.canterbury.seng303.seng303_assignment_2.repository

import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserPreferences
import nz.ac.canterbury.seng303.seng303_assignment_2.util.comparePassword
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

class UserRepository(
    private val defaultContext: CoroutineContext,
    private val userDao: UserDao
) {
    suspend fun validateHashedPassword(userName: String, plainTextPassword: String): Boolean {
        return withContext(coroutineContext) {
            val userCredentials = userDao.getUserStoredCredentials(userName)
            comparePassword(plainTextPassword, userCredentials)
        }
    }

    suspend fun loadSampleData() {
        withContext(defaultContext) {
            val sampleUsers = User.getSampleData()
            userDao.deleteAll()
            userDao.insertAll(*sampleUsers.toTypedArray())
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

    suspend fun getPreferences(userId: Int): UserPreferences {
        return userDao.getPreferencesByUser(userId)
    }

    suspend fun updatePreferences(userId: Int, preferences: UserPreferences) {
        val user = userDao.getUserByUserId(userId)
        if (user != null) {
            val updatedUser = user.copy(preferences = preferences)
            userDao.updateUser(updatedUser)
        }
    }
}