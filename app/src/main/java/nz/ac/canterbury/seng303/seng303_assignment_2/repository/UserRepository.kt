package nz.ac.canterbury.seng303.seng303_assignment_2.repository

import android.util.Log
import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.comparePassword
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class UserRepository(private val defaultContext: CoroutineContext,
                     private val userDao: UserDao
) {
    suspend fun validateHashedPassword(userName: String, plainTextPassword: String): Boolean {
        return withContext(coroutineContext) {
            val userCredentials = userDao.getUserStoredCredentials(userName)
            comparePassword(plainTextPassword, userCredentials)
        }
    }
    suspend fun loadSampleData(): Unit {
        withContext(defaultContext) {
            val sampleUsers = User.getSampleData()
            userDao.deleteAll()
            userDao.insertAll(*sampleUsers.toTypedArray())
        }
    }

}