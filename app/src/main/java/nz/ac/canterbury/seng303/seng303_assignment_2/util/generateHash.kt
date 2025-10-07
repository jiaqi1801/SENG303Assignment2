package nz.ac.canterbury.seng303.seng303_assignment_2.util
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val ALGORITHM = "PBKDF2withHmacSHA512"
const val ITERATIONS = 120_000
const val SALT_LENGTH = 16
const val KEY_LENGTH = 256



@OptIn(ExperimentalStdlibApi::class)
fun generateHash(password: String, salt: ByteArray = ByteArray(SALT_LENGTH)): UserCredentials {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    if (salt.contentEquals(ByteArray(SALT_LENGTH))) {
        SecureRandom().nextBytes(salt)
    }
    val keySpec = PBEKeySpec(password.toCharArray(), salt,  ITERATIONS, KEY_LENGTH)
    val secretKey = keyFactory.generateSecret(keySpec)
    keySpec.clearPassword()
    val userCredentials: UserCredentials = UserCredentials(secretKey.encoded.toHexString(), keySpec.salt.toHexString())
    return userCredentials
}

fun comparePassword(passwordToTest: String, retrievedUserCredentials: UserCredentials): Boolean {
    val saltByteArray = retrievedUserCredentials.salt
                        .chunked(2)
                        .map {it -> it.toUInt(16).toByte()}.toByteArray()
    val passwordToCheckCredentials = generateHash(passwordToTest, saltByteArray)
    return passwordToCheckCredentials.hashedPassword == retrievedUserCredentials.hashedPassword
}