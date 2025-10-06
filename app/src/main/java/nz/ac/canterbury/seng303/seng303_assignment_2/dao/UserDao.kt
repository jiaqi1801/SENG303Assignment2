package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserCredentials

@Dao
interface UserDao {
    @Query("SELECT * FROM user")
    fun getAll(): Flow<List<User>>

    @Query("SELECT * FROM user WHERE uid IN (:userIds)")
    fun loadAllByIds(userIds: IntArray): List<User>

    @Query("SELECT * FROM user WHERE first_name LIKE :first AND " +
            "last_name LIKE :last LIMIT 1")
    fun findByName(first: String, last: String): User

    @Insert
    fun insertAll(vararg users: User)

    @Query("DELETE FROM user")
    fun deleteAll(): Unit
    @Delete
    fun delete(user: User)

    @Query(value = "SELECT hashed_password AS hashedPassword, salt FROM user WHERE username = :userName")
    suspend fun getUserStoredCredentials(userName: String): UserCredentials
}