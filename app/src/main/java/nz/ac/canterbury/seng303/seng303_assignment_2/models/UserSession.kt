package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.datastore.core.Serializer
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

data class UserSession(private val userId: Int, private val userSessionToken: String) {
    companion object {
        fun getDefaultInstance(): UserSession {
            return UserSession(-1, "")
        }
    }
}

object UserSessionSerializer : Serializer<UserSession> {
    override val defaultValue: UserSession = UserSession.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): UserSession =
        runCatching {
            Json.decodeFromString<UserSession>(input.readBytes().decodeToString())
        }.getOrDefault(defaultValue)

    override suspend fun writeTo(t: UserSession, output: OutputStream) {
        output.write(Json.encodeToString(t).toByteArray())
    }
}