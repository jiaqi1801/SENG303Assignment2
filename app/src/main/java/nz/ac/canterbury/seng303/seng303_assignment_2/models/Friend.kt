package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.room.ColumnInfo
import androidx.room.Entity

@Entity(primaryKeys = ["user_id", "friend_id"])
data class Friend(
    @ColumnInfo(name = "user_id") val uid: Int,
    @ColumnInfo(name = "friend_id") val fid: Int,
    @ColumnInfo(name = "status") val status: Int, // 0 = none, 1 = request sent, 2 = friends
    @ColumnInfo(name = "sender_id") val senderId: Int?
) {
    companion object {
        fun getSampleData(): List<Friend> {
            return listOf(
                Friend(uid = 1, fid = 2, 2, null),
                Friend(uid = 2, fid = 1, 2, null),
                Friend(uid = 1, fid = 3, 1, 1),
                Friend(uid = 3, fid = 1, 1, 1),
                Friend(uid = 3, fid = 2, 2, null),
                Friend(uid = 2, fid = 3, 2, null),
            )
        }
    }
}