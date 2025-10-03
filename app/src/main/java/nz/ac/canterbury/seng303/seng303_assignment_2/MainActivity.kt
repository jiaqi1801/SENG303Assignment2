package nz.ac.canterbury.seng303.seng303_assignment_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.mapbox.maps.MapView
import nz.ac.canterbury.seng303.seng303_assignment_2.screens.GamePlay
import nz.ac.canterbury.seng303.seng303_assignment_2.ui.theme.Seng303assignment2Theme
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission

class MainActivity : ComponentActivity() {

    private lateinit var locationPermission: LocationPermission
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        locationPermission = LocationPermission.create(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        setContent {
            Seng303assignment2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    Box(modifier = Modifier.padding(innerPadding)) {
                        GamePlay(locationPermission, fusedLocationClient)
                    }

                }
            }
        }
    }
}
