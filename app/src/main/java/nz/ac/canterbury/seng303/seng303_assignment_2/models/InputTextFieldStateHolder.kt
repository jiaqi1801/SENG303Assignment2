import android.renderscript.ScriptGroup
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState

class InputTextFieldStateHolder(private val isSecret: Boolean,
                                placeHolderText: String,
                                label: String) {

    val placeHolderText: String = if (isSecret) "********" else placeHolderText
    val labelText = label
    var textFieldValue: String by mutableStateOf("")
        private set
    var textFieldState: InputTextFieldState by mutableStateOf<InputTextFieldState>(
        InputTextFieldState.UNSET
    )
        private set

    var helperText = ""

    fun updateTextField(newValue: String) {
        textFieldValue = newValue
        updateFieldState()
    }

    fun isReadyToSubmit(): Boolean {
        return textFieldState === InputTextFieldState.VALID
    }


    private fun isValidPassword(): Boolean {
        return textFieldValue.any {c -> c.isDigit()} &&
                textFieldValue.any {c -> c.isLowerCase()} &&
                textFieldValue.any {c -> c.isUpperCase()} &&
                textFieldValue.length >= 6
    }

    fun resetAsInvalid() {
        reset()
        textFieldState = InputTextFieldState.INVALID
    }

    private fun updateSecretState() {

        if (isValidPassword()) {
            helperText = ""
            textFieldState = InputTextFieldState.VALID
        } else {
            helperText = "The password field must be at least 6 characters long and contain each of the following: " +
                         "lower-case letter, upper-case letter and a numeric value"
            textFieldState = InputTextFieldState.INCOMPLETE
        }
    }

    private fun updateTextFieldState() {
        if (textFieldValue.length < 2) {
            helperText = "The length of this field must be greater than two characters."
            textFieldState = InputTextFieldState.INCOMPLETE
        } else {
            helperText = ""
            textFieldState = InputTextFieldState.VALID
        }
    }

    fun updateFieldState() {
        if (isSecret) {
            updateSecretState()
        } else {
            updateTextFieldState()
        }
    }

    fun reset() {
        updateTextField("")
        textFieldState = InputTextFieldState.UNSET
        helperText = ""
    }


}