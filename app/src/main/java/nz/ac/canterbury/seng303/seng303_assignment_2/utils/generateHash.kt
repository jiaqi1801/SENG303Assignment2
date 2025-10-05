package nz.ac.canterbury.seng303.seng303_assignment_2.utils
import java.security.SecureRandom
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val ALGORITHM = "PBEwithHmacSHA512AndAES_256"
const val ITERATIONS = 120_000

const val SALT_LENGTH = 16



@OptIn(ExperimentalStdlibApi::class)
fun generateHash(password: String, salt: ByteArray): Credentials {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    val saltArray = ByteArray(SALT_LENGTH)
    SecureRandom().nextBytes(saltArray)
    val keySpec = PBEKeySpec(password.toCharArray(), saltArray,  ITERATIONS)
    val secretKey = keyFactory.generateSecret(keySpec)
    keySpec.clearPassword()
    val credentials: Credentials = Credentials(secretKey.toString(), keySpec.salt.toHexString())
    return credentials
}

fun comparePassword(passwordToTest: String, retrievedCredentials: Credentials): Boolean {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    val saltArray = retrievedCredentials.salt.chunked(2)
        .map {value -> value.toInt(16).toByte()}.toByteArray() // convert to byte array
    val keySpec = PBEKeySpec(passwordToTest.toCharArray(), saltArray,  ITERATIONS)
    val secretKey = keyFactory.generateSecret(keySpec)
    return secretKey.toString() == retrievedCredentials.hashedPassword

}