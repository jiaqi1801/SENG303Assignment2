package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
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

    @Query("SELECT * FROM user WHERE uid = :userId")
    suspend fun searchByUserId(userId: Int): List<User>

    @Insert
    fun insertAll(vararg users: User)

    @Query("DELETE FROM user")
    fun deleteAll(): Unit
    @Delete
    fun delete(user: User)

    @Query(value = "SELECT hashed_password AS hashedPassword, salt FROM user WHERE username = :userName")
    suspend fun getUserStoredCredentials(userName: String): UserCredentials

    @Query("UPDATE user SET distance = distance + :distance WHERE uid = :userId")
    suspend fun updateDistance(userId: Int, distance: Float)

    @Query("SELECT distance FROM user WHERE uid = :userId")
    suspend fun getDistanceByUserId(userId: Int): Float

    @Query("SELECT * FROM user WHERE uid = :userId")
    suspend fun getUserByUserId(userId: Int): User?

    @Query("SELECT points FROM user WHERE uid = :userId")
    suspend fun getPointsByUser(userId: Int): Int

    @Query("UPDATE user SET points = points + :points WHERE uid = :userId")
    suspend fun updatePoints(userId: Int, points: Int)

    @Query("SELECT * FROM user ORDER BY distance DESC")
    fun getLeaderboard(): Flow<List<User>>

    @Query("UPDATE User SET distance = 0")
    suspend fun resetAllDistances()

    @Query("UPDATE user SET preferences = :preferences WHERE uid = :userId")
    suspend fun updatePreferencesByUser(userId: Int, preferences: UserPreferences)

    @Query("SELECT preferences FROM user WHERE uid = :userId")
    suspend fun getPreferencesByUser(userId: Int): UserPreferences
}