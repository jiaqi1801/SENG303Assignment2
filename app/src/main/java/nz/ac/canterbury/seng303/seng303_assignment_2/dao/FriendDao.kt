package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User

@Dao
interface FriendDao {
    @Insert
    suspend fun addFriend(friend: Friend)

    @Query("SELECT * FROM Friend WHERE user_id = :uid")
    suspend fun getFriends(uid: Int): List<Friend>

    @Delete
    suspend fun removeFriend(friend: Friend)
}