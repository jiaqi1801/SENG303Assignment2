package nz.ac.canterbury.seng303.seng303_assignment_2.repository

import kotlinx.coroutines.withContext
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.utils.UserCredentials
import nz.ac.canterbury.seng303.seng303_assignment_2.utils.comparePassword
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.coroutineContext

class UserRepository(private val defaultContext: CoroutineContext,
                     private val userDao: UserDao
) {
    suspend fun validateHashedPassword(userName: String, plainTextPassword: String): Boolean {
        return withContext(coroutineContext) {
            val userCredentials = userDao.getUserStoredCredentials(userName)
            comparePassword(plainTextPassword, userCredentials)
        }
    }
}