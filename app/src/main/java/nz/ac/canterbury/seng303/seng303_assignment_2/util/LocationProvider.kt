package nz.ac.canterbury.seng303.seng303_assignment_2.util

import android.Manifest
import android.content.Context
import android.os.Looper
import android.widget.Toast
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority

class LocationProvider(ctx: Context, private val fusedLocationClient: FusedLocationProviderClient) {

    private val locationReq =
        LocationRequest.Builder(1000).setPriority(Priority.PRIORITY_HIGH_ACCURACY).build()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(p0: LocationResult) {
            super.onLocationResult(p0)
            for (location in p0.locations) {
//                Toast.makeText(ctx, "Got location $location", Toast.LENGTH_LONG).show()
            }
        }
    }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun startLocationUpdates() {
        fusedLocationClient.requestLocationUpdates(
            locationReq,
            locationCallback,
            Looper.getMainLooper()
        )
    }
}