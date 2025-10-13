package nz.ac.canterbury.seng303.seng303_assignment_2.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import nz.ac.canterbury.seng303.seng303_assignment_2.models.DistanceRecord
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserDistance

@Dao
interface DistanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateDistance(distanceRecord: DistanceRecord)

    @Query("SELECT * FROM DistanceRecord WHERE uid = :uid")
    suspend fun getDistance(uid: Int): DistanceRecord?

    @Query("""
        SELECT User.uid, User.first_name, User.last_name, DistanceRecord.distance
        FROM User
        INNER JOIN DistanceRecord ON User.uid = DistanceRecord.uid
        ORDER BY DistanceRecord.distance DESC
    """)
    suspend fun getLeaderboard(): List<UserDistance>
}
