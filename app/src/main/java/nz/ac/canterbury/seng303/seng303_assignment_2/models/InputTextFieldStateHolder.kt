import android.renderscript.ScriptGroup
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
        updateSecretState()
    }

    fun isReadyToSubmit(): Boolean {
        return textFieldState === InputTextFieldState.VALID
    }



    private fun updateSecretState() {
        if (textFieldValue.length < 5) {
            textFieldState = InputTextFieldState.INVALID
            helperText = "invalid field"
        } else {
            textFieldState = InputTextFieldState.VALID
            helperText = ""
        }
    }

    private fun updateTextFieldState() {
        if (textFieldValue.length < 2) {
            textFieldState = InputTextFieldState.INVALID
            helperText = "The length must be greater than two characters"
        } else {
            textFieldState = InputTextFieldState.VALID
            helperText = ""
        }
    }

    fun updateFieldState(newState: InputTextFieldState) {
        if (isSecret) {
            updateSecretState()
        } else {
            updateTextFieldState()
        }
    }

    fun reset() {
        updateTextField("")
        updateFieldState(InputTextFieldState.UNSET)
        helperText = ""
    }


}