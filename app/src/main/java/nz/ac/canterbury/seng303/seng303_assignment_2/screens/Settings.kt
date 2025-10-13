package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun Settings(isDarkMode: Boolean, updateDarkMode: (newState: Boolean) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column() {
            Text(
                text = "Settings Page",
                style = MaterialTheme.typography.headlineMedium
            )
            Switch(
                isDarkMode,
                onCheckedChange = { it -> updateDarkMode(it) })
        }
    }
}


