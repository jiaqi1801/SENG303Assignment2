//package nz.ac.canterbury.seng303.seng303_assignment_2.util
//
//import android.Manifest
//import android.content.Context
//import android.location.Location
//import android.os.Looper
//import android.widget.Toast
//import androidx.annotation.RequiresPermission
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableFloatStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.runtime.setValue
//import com.google.android.gms.location.FusedLocationProviderClient
//import com.google.android.gms.location.LocationCallback
//import com.google.android.gms.location.LocationRequest
//import com.google.android.gms.location.LocationResult
//import com.google.android.gms.location.Priority
//import com.mapbox.geojson.Point
//
//@Composable
//fun LocationProvider(
//    ctx: Context,
//    fusedLocationClient: FusedLocationProviderClient
//) {
//    var userDistanceTravelled by rememberSaveable { mutableFloatStateOf(0F) }
//    var usersCurrentLocation by remember { mutableStateOf<Point?>(null) }
//
//    val locationReq =
//        LocationRequest.Builder(1000).setPriority(Priority.PRIORITY_HIGH_ACCURACY).build()
//
//    private val locationCallback = object : LocationCallback() {
//        override fun onLocationResult(p0: LocationResult) {
//            super.onLocationResult(p0)
//            for (location in p0.locations) {
//                Toast.makeText(ctx, "Got location $location", Toast.LENGTH_LONG).show()
//                onLocationUpdate(location)
//            }
//        }
//    }
//
//    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
//    fun startLocationUpdates() {
//        fusedLocationClient.requestLocationUpdates(
//            locationReq,
//            locationCallback,
//            Looper.getMainLooper()
//        )
//    }
//}
