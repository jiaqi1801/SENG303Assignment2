package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "username") val userName: String,
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    @ColumnInfo(name = "hashed_password") val hashedPassword: String,
    @ColumnInfo(name = "salt") val salt: String
)
