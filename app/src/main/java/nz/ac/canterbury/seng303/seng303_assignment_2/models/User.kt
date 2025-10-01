package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.foundation.pager.PagerSnapDistance

data class User(
    val id: Int,
    val name: String,
    val distance: Int
) {
    companion object {
        fun getUsers(): List<User> {
            return listOf(
                User(
                    1,
                    "Anh",
                    30
                ),
                User(
                    2,
                    "John",
                    25
                ),
                User(
                    3,
                    "Jane",
                    20
                )
            )
        }
    }
}
