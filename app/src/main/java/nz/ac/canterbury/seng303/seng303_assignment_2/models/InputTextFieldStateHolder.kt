import android.app.Application
import android.renderscript.ScriptGroup
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import nz.ac.canterbury.seng303.seng303_assignment_2.models.InputTextFieldState
import nz.ac.canterbury.seng303.seng303_assignment_2.R

class InputTextFieldStateHolder(private val application: Application,
                                private val isSecret: Boolean,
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
            helperText = application.getString(R.string.invalid_password_field)
            textFieldState = InputTextFieldState.INCOMPLETE
        }
    }

    private fun updateTextFieldState() {
        if (textFieldValue.length < 2) {
            helperText = application.applicationContext.getString(R.string.invalid_text_field)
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