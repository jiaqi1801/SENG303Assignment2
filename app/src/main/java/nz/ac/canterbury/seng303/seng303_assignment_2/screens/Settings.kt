package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.models.FoodColours
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Pacman
import nz.ac.canterbury.seng303.seng303_assignment_2.util.UserSessionManager
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.SettingsViewModel

@Composable
fun Settings(
    settingsViewModel: SettingsViewModel,
    navController: NavController,
    userSessionManager: UserSessionManager
) {

    val ctx = LocalContext.current
    var userId: Int? = null

    LaunchedEffect(Unit) {
        userId = userSessionManager.getUserId()
        settingsViewModel.getPreferences(userId)
    }

    val selectedPacman by settingsViewModel.selectedPacman.collectAsStateWithLifecycle()
    val selectedColor by settingsViewModel.selectedColour.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
    ) {

        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(16.dp)
        ) {
            Text(
                text = ctx.getString(R.string.settings_page) ,
                style = MaterialTheme.typography.headlineMedium
            )
        }


        Switch(
            settingsViewModel.isDarkMode,
            onCheckedChange = { it -> settingsViewModel.updateIsDarkMode(it) })

        HorizontalDivider()

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp)
        ) {
            items(
                Pacman.getAllOptions(),
                key = { pacmanOption -> pacmanOption.nameResource }) { pacmanOption: Pacman ->
                Column(
                    modifier = Modifier
                        .padding(8.dp)
                        .border(1.dp, Color.LightGray)
                        .clickable {
                            settingsViewModel.selectPacman(pacmanOption)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Box() {
                            Image(
                                painter = painterResource(pacmanOption.imageResource),
                                contentDescription = ctx.getString(pacmanOption.nameResource),
                                modifier = Modifier.size(120.dp),
                                contentScale = ContentScale.Crop
                            )
                            if (pacmanOption.nameResource == selectedPacman.nameResource) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    tint = Color.White,
                                    contentDescription = ctx.getString(R.string.selected),
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(80.dp)
                                        .background(
                                            Color.Black.copy(alpha = 0.6f),
                                            shape = CircleShape
                                        )
                                )
                            }

                        }

                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = ctx.getString(pacmanOption.nameResource),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        HorizontalDivider()

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp)
        ) {
            items(FoodColours.getColourOptions(), key = { colour -> colour.toString() }) {
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(it)
                        .border(1.dp, Color.LightGray)
                        .size(50.dp)
                        .clickable {
                            settingsViewModel.selectColour(it)
                        }
                ) {
                    if (selectedColor == it) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            tint = Color.White,
                            contentDescription = ctx.getString(R.string.selected),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(35.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.6f),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = {
                    if (userId != null) {
                        settingsViewModel.savePreferences(userId)
                    }
                    Toast.makeText(
                        ctx,
                        ctx.getString(R.string.save_settings_success),
                        Toast.LENGTH_SHORT
                    )
                        .show()
                    navController.navigate("UserProfile")

                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text(ctx.getString(R.string.save))
            }
            Button(
                onClick = {
                    navController.navigate("UserProfile")
                },
                modifier = Modifier.padding(16.dp)
            ) {
                Text(ctx.getString(R.string.cancel))
            }
        }

        Button(
            onClick = {
                UserSessionManager(ctx).clearSession()
                settingsViewModel.logout()
                navController.navigate("SignIn")
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(ctx.getString(R.string.logout))
        }
    }
}