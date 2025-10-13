package nz.ac.canterbury.seng303.seng303_assignment_2.util


data class UserCredentials(val hashedPassword: String, val salt: String) {

    fun isNullCredential() : Boolean {
        return hashedPassword == "" &&
                salt == ""
    }
    companion object {
        fun getNullCredential(): UserCredentials {
            return UserCredentials("", "")
        }

    }
}

