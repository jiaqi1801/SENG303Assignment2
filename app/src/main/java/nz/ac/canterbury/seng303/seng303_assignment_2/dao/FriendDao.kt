package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User

@Dao
interface FriendDao {
    @Insert
    suspend fun addFriend(friend: Friend)

    @Query("SELECT * FROM Friend WHERE user_id = :uid")
    suspend fun getFriends(uid: Int): List<Friend>

//    @Query("Select u.* FROM User AS u INNER JOIN Friend AS f on u.uid = f.friend_id WHERE f.user_id = :uid")
//    suspend fun getFriendsForLeaderboard(uid: Int): List<User>

    @Delete
    suspend fun removeFriend(friend: Friend)

    @Query("""
    SELECT u.* FROM user AS u
    INNER JOIN Friend AS f ON u.uid = f.friend_id
    WHERE f.user_id = :uid AND f.status = 2
    """)
    suspend fun getFriendsByUserId(uid: Int): List<User>

    @Insert
    suspend fun insertAll(vararg friends: Friend)

    @Query("DELETE FROM Friend")
    suspend fun deleteAll()

    @Query("""
        SELECT * FROM Friend
        WHERE (user_id = :currentUserId AND friend_id = :otherUserId)
        OR (user_id = :otherUserId AND friend_id = :currentUserId)
        LIMIT 1
        """)
    suspend fun getFriendStatus(currentUserId: Int, otherUserId: Int): Friend?

    @Query("""
        DELETE FROM Friend
        WHERE (user_id = :userId AND friend_id = :friendId)
           OR (user_id = :friendId AND friend_id = :userId)
    """)
    suspend fun removeFriendship(userId: Int, friendId: Int)

    @Query("""
        SELECT u.* FROM user AS u
        INNER JOIN Friend AS f ON u.uid = f.user_id
        WHERE f.friend_id = :currentUserId AND f.status = 1
        """)
    suspend fun getIncomingFriendRequests(currentUserId: Int): List<User>

}