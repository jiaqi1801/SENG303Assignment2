package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DistanceRecord(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "distance") val distance: Double
)
