package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import nz.ac.canterbury.seng303.seng303_assignment_2.util.generateHash

@Entity
data class User(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "username") val userName: String,
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    @ColumnInfo(name = "hashed_password") val hashedPassword: String,
    @ColumnInfo(name = "salt") val salt: String,
    @ColumnInfo(name = "distance") val distance: Float
) {
    companion object {
        fun getSampleData(): List<User> {
            val defaultPasswords = listOf(
                generateHash("default"),
                generateHash("default"),
                generateHash("default")
            ) // generate three password hashes with different salts (giving different values)
            return listOf(
                User(
                    1,
                    "alice",
                    "Alice",
                    "Smith",
                    defaultPasswords[0].hashedPassword,
                    defaultPasswords[0].salt,
                    0F
                ),
                User(
                    2,
                    "bob",
                    "Bob",
                    "Johnson",
                    defaultPasswords[1].hashedPassword,
                    defaultPasswords[1].salt,
                    0F
                ),
                User(
                    3,
                    "charlie",
                    "Charlie",
                    "Lee",
                    defaultPasswords[2].hashedPassword,
                    defaultPasswords[2].salt,
                    0F
                )
            )
        }
    }
}
