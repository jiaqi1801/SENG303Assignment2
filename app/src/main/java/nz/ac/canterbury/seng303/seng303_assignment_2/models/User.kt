package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import nz.ac.canterbury.seng303.seng303_assignment_2.util.generateHash

@Entity(
    tableName = "user",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "username") val userName: String,
    @ColumnInfo(name = "first_name") val firstName: String,
    @ColumnInfo(name = "last_name") val lastName: String,
    @ColumnInfo(name = "hashed_password") val hashedPassword: String,
    @ColumnInfo(name = "salt") val salt: String,
    @ColumnInfo(name = "steps") val steps: Int = 0,
    @ColumnInfo(name = "description") val description: String = "",
    @ColumnInfo(name = "distance") val distance: Float = 0f,
    @ColumnInfo(name = "points") val points: Int = 0
) {
    companion object {

        fun getNullUser(): User {
            return User(-1,
                        "",
                        "",
                        "", "", "", -1, "", -1.0f, -1)
        }

        fun isNullUser(user: User): Boolean {
            return user == getNullUser()
        }
        fun getSampleData(): List<User> {
            val defaultPasswords = listOf(
                generateHash("Default1"),
                generateHash("Default1"),
                generateHash("Default1")
            ) // generate three password hashes with different salts (giving different values)
            return listOf(
                User(
                    1,
                    "AliceLovesWalking",
                    "Alice",
                    "Smith",
                    defaultPasswords[0].hashedPassword,
                    defaultPasswords[0].salt,
                    3923,
                    "I love to walk",
                    100F,
                    10
                ),
                User(
                    2,
                    "Bobonator",
                    "Bob",
                    "Johnson",
                    defaultPasswords[1].hashedPassword,
                    defaultPasswords[1].salt,
                    14,
                    "Bob",
                    0F,
                    1
                ),
                User(
                    3,
                    "Charlie1234",
                    "Charlie",
                    "Lee",
                    defaultPasswords[2].hashedPassword,
                    defaultPasswords[2].salt,
                    34829304,
                    "Lorem ipsum bluh bluh",
                    0F,
                    0
                ),
                User(
                    4,
                    "DamO",
                    "Damien",
                    "Oswald",
                    defaultPasswords[2].hashedPassword,
                    defaultPasswords[2].salt,
                    4200,
                    "Lorem ipsum bluh bluh",
                    0F,
                    0
                ),
                User(
                    5,
                    "Lorem",
                    "Lory",
                    "Ipus",
                    defaultPasswords[2].hashedPassword,
                    defaultPasswords[2].salt,
                    23231,
                    "Lorem ipsum bluh bluh",
                    0F,
                    0
                )
            )
        }
    }
}
