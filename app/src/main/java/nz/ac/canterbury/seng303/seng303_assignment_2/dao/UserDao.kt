package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserDistance
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserPreferences
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserCredentials

@Dao
interface UserDao {
    @Query("SELECT * FROM user")
    fun getAll(): Flow<List<User>>

    @Query("SELECT * FROM user WHERE uid IN (:userIds)")
    fun loadAllByIds(userIds: IntArray): List<User>

    @Query("SELECT * FROM user WHERE username LIKE :username")
    suspend fun searchByUserName(username: String): List<User>

    @Query("SELECT COUNT(*) FROM user WHERE username = :username")
    suspend fun isUsernameTaken(username: String): Int

    @Insert
    suspend fun addUser(user: User)
    @Insert
    fun insertAll(vararg users: User)

    @Query("DELETE FROM user")
    fun deleteAll(): Unit

    @Delete
    fun delete(user: User)

    @Query(value = "SELECT hashed_password AS hashedPassword, salt FROM user WHERE username = :userName")
    suspend fun getUserStoredCredentials(userName: String): List<UserCredentials>

    @Query("UPDATE user SET distance = distance + :distance WHERE uid = :userId")
    suspend fun updateDistance(userId: Int, distance: Float)

    @Query("SELECT distance FROM user WHERE uid = :userId")
    suspend fun getDistanceByUserId(userId: Int): Float

    @Query("SELECT * FROM user WHERE uid = :userId")
    suspend fun getUserByUserId(userId: Int): User?

    @Query("SELECT * FROM user WHERE username = :username")
    suspend fun getUserByUsername(username: String): List<User>


    @Query("SELECT points FROM user WHERE uid = :userId")
    suspend fun getPointsByUser(userId: Int): Int

    @Query("UPDATE user SET points = points + :points WHERE uid = :userId")
    suspend fun updatePoints(userId: Int, points: Int)

    @Query("SELECT * FROM user ORDER BY distance DESC")
    suspend fun getLeaderboard(): List<User>

    @Query("UPDATE User SET distance = 0")
    suspend fun resetAllDistances()

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT preferences FROM user WHERE uid = :userId")
    suspend fun getPreferencesByUser(userId: Int): UserPreferences?

    @Query("""
        SELECT COUNT(*) 
        FROM user 
        WHERE distance > (
        SELECT distance 
        FROM user 
        WHERE uid = :userId)
    """)
    suspend fun getUserRank(userId: Int): Int
}