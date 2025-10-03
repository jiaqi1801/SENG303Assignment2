package nz.ac.canterbury.seng303.seng303_assignment_2.utils
import java.security.SecureRandom
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

val ALGORITHM = "PBEwithHmacSHA512AndAES_256"
val ITERATIONS = 120_000

val SALT_LENGTH = 16



fun generateHash(password: String): String {
    val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
    val saltArray = ByteArray(SALT_LENGTH)
    SecureRandom().nextBytes(saltArray)
    val keySpec = PBEKeySpec(password.toCharArray(), saltArray,  ITERATIONS)
    val secret = keyFactory.generateSecret(keySpec)
    keySpec.clearPassword()
    return secret.toString()
}

fun comparePassword(passwordToTest: String, hashedPassword:  String, salt: ByteArray) {

}