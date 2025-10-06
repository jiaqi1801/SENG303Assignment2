package nz.ac.canterbury.seng303.seng303_assignment_2.util

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts

class LocationPermission private constructor(
    private val activity: ComponentActivity
) {

    private val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    private lateinit var launcher: ActivityResultLauncher<Array<String>>
    var permissionGrantedCallback: (() -> Unit)? = null
    var permissionDeniedCallback: (() -> Unit)? = null

    companion object {
        fun create(activity: ComponentActivity): LocationPermission {
            val locationPermission = LocationPermission(activity)
            locationPermission.init()
            return locationPermission
        }
    }

    private fun init() {
        this.launcher =
            this.activity.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionsGranted ->
                val fineLocationGranted = permissionsGranted.getOrElse(permissions[0], { false })
                val coarseLocationGranted = permissionsGranted.getOrElse(permissions[1], { false })
                when {
                    fineLocationGranted || coarseLocationGranted -> {
                        permissionGrantedCallback?.invoke()
                    }

                    else -> {
                        permissionDeniedCallback?.invoke()
                    }
                }
            }
    }

    fun requestPermission() {
        launcher.launch(permissions)
    }

}