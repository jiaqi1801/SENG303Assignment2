package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import android.Manifest
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationProvider

@Composable
fun GamePlay(
    locationPermission: LocationPermission,
    fusedLocationClient: FusedLocationProviderClient
) {
    val ctx = LocalContext.current

//    ===================== Set up location permissions call back functions =====================
    val locationProvider = LocationProvider(ctx, fusedLocationClient)

    locationPermission.permissionGrantedCallback = {
        if (ActivityCompat.checkSelfPermission(
                ctx,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(
                ctx,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PERMISSION_GRANTED
        ) {
            locationProvider.startLocationUpdates()
        }
    }

    locationPermission.permissionDeniedCallback = {
        Toast.makeText(ctx, "Denied", Toast.LENGTH_LONG).show()
    }

//    If location permission is already granted, start monitoring location.
//    Otherwise request permission.
    if (ActivityCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PERMISSION_GRANTED
        || ActivityCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PERMISSION_GRANTED
    ) {
        locationProvider.startLocationUpdates()
    } else {
        locationPermission.requestPermission()
    }


//  ============================================ UI ============================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(BorderStroke(1.dp, Color.Gray))
    ) {
        MapboxMap(
            Modifier.fillMaxSize(),
            mapViewportState = rememberMapViewportState {
                setCameraOptions {
                    zoom(2.0)
                    center(Point.fromLngLat(-98.0, 39.5))
                    pitch(0.0)
                    bearing(0.0)
                }
            }
        )
    }
}


