package nz.ac.canterbury.seng303.seng303_assignment_2.models

import androidx.compose.ui.graphics.Color

data class UserPreferences(
    val foodColour: Color,
    val pacman: Pacman
) {
    companion object {
        fun defaultPreferences(): UserPreferences {
            return UserPreferences(Color(0xFFFF73D6), Pacman.defaultPacman())
        }

    }
}
