package nz.ac.canterbury.seng303.seng303_assignment_2.util
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val ALGORITHM = "PBKDF2withHmacSHA512"
const val ITERATIONS = 120_000

const val SALT_LENGTH = 16



@OptIn(ExperimentalStdlibApi::class)
fun generateHash(password: String): UserCredentials {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    val saltArray = ByteArray(SALT_LENGTH)
    SecureRandom().nextBytes(saltArray)
    val keySpec = PBEKeySpec(password.toCharArray(), saltArray,  ITERATIONS, 256)
    val secretKey = keyFactory.generateSecret(keySpec)
    keySpec.clearPassword()
    val userCredentials: UserCredentials = UserCredentials(secretKey.encoded.toHexString(), keySpec.salt.toHexString())
    return userCredentials
}

fun comparePassword(passwordToTest: String, retrievedUserCredentials: UserCredentials): Boolean {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    val saltArray = retrievedUserCredentials.salt.chunked(2)
        .map {value -> value.toInt(16).toByte()}.toByteArray() // convert to byte array
    val keySpec = PBEKeySpec(passwordToTest.toCharArray(), saltArray,  ITERATIONS)
    val secretKey = keyFactory.generateSecret(keySpec)
    return secretKey.toString() == retrievedUserCredentials.hashedPassword

}