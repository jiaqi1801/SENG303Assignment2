package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.PermissionChecker.PERMISSION_DENIED
import androidx.core.content.PermissionChecker.PERMISSION_GRANTED
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.mapbox.geojson.Point
import com.mapbox.maps.MapLoaded
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.RenderedQueryGeometry
import com.mapbox.maps.RenderedQueryOptions
import com.mapbox.maps.ScreenBox
import com.mapbox.maps.ScreenCoordinate
import com.mapbox.maps.Style
import com.mapbox.maps.coroutine.queryRenderedFeatures
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.ColorValue
import com.mapbox.maps.extension.compose.style.layers.generated.CircleLayer
import com.mapbox.maps.extension.compose.style.sources.GeoJSONData
import com.mapbox.maps.extension.compose.style.sources.generated.rememberGeoJsonSourceState
import com.mapbox.maps.plugin.LocationPuck3D
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.locationcomponent.location
import kotlinx.coroutines.delay
import nz.ac.canterbury.seng303.seng303_assignment_2.R
import nz.ac.canterbury.seng303.seng303_assignment_2.util.FoodCalculator
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.viewmodels.GamePlayViewModel

var LAYER_IDS = emptyList<String>()


@OptIn(MapboxExperimental::class)
@Composable
fun GamePlay(
    locationPermission: LocationPermission,
    fusedLocationProvider: FusedLocationProviderClient,
    gamePlayViewModel: GamePlayViewModel
) {
    val ctx = LocalContext.current


//    ============================== Set up location provider ==============================
    val userDistance by gamePlayViewModel.distance.collectAsStateWithLifecycle()
    var usersCurrentLocation by remember { mutableStateOf<Point?>(null) }

    val locationReq =
        LocationRequest.Builder(1000).setPriority(Priority.PRIORITY_HIGH_ACCURACY).build()

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                val location = p0.lastLocation
                if (location != null) {
                    if (usersCurrentLocation == null) {
                        usersCurrentLocation =
                            Point.fromLngLat(location.longitude, location.latitude)
                    }

                    val previousLocation = Location("previous")
                    val nextLocation = location
                    previousLocation.latitude = usersCurrentLocation!!.latitude()
                    previousLocation.longitude = usersCurrentLocation!!.longitude()

                    val distanceTravelledKM = previousLocation.distanceTo(nextLocation) / 1000F

                    if (distanceTravelledKM > 0.01F && distanceTravelledKM < 1F && location.accuracy < 10F && location.speed > 0.5F) {
                        Toast.makeText(ctx, "Got location $location", Toast.LENGTH_LONG).show()
                        gamePlayViewModel.addDistance(distanceTravelledKM)
                        usersCurrentLocation =
                            Point.fromLngLat(location.longitude, location.latitude)
                    }
                }
            }
        }
    }

    @RequiresPermission(anyOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                ctx,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            || ActivityCompat.checkSelfPermission(
                ctx,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationProvider.requestLocationUpdates(
                locationReq,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

//    ===================== Set up location permissions call back functions =====================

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
//            startLocationUpdates()
        }
    }

//    ============================= Request location permission =============================

    if (ActivityCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PERMISSION_DENIED
        && ActivityCompat.checkSelfPermission(
            ctx,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PERMISSION_DENIED
    ) {
        locationPermission.requestPermission()
    }

//  ================================= User location indicator =================================

    val locationIndicator = LocationPuck3D(
        modelUri = "asset://pacman/pacman_that_nobody_asked_for.glb",
        modelScale = listOf(0.4f, 0.4f, 0.4f)
    )

//  ====================================== Remember stuff ======================================

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            zoom(2.0)
            center(Point.fromLngLat(-98.0, 39.5))
            pitch(0.0)
            bearing(0.0)
        }
    }

    var playerWalking by rememberSaveable { mutableStateOf(false) }

//  =================================== Load in geo json file ===================================

    var geoJsonString by remember { mutableStateOf("") }

    // Read GeoJSON from assets
    LaunchedEffect(Unit) {
        geoJsonString = ctx.assets.open("food/food.geo.json").bufferedReader().use { it.readText() }
    }

    val geoJsonSource = rememberGeoJsonSourceState(sourceId = "my-geojson-source")

    // Set data when geoJsonString is loaded
    if (geoJsonString.isNotEmpty()) {
        geoJsonSource.data = GeoJSONData(geoJsonString)
    }

//  =================================== Custom button colors ===================================

    val buttonColorsPaused = ButtonDefaults.buttonColors()

    val buttonColorsWalking = ButtonColors(
        containerColor = Color(0xCC6650a4),
        contentColor = Color(0xFF000000),
        disabledContainerColor = Color(0xFFFFFFFF),
        disabledContentColor = Color(0xFFFFFFFF)
    )
//  ============================================ UI ============================================

    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(BorderStroke(1.dp, Color.Gray))
    ) {

        ResetCameraTargetButton(Modifier.align(Alignment.TopEnd)) {
            mapViewportState.transitionToFollowPuckState()
        }

        StartWalkingButton(
            {
                playerWalking = !playerWalking
                if (!playerWalking) {
                    Toast.makeText(ctx, "Stop tracking location", Toast.LENGTH_LONG).show()
                    fusedLocationProvider.removeLocationUpdates(locationCallback)
                    gamePlayViewModel.saveDistanceDB(1)
                } else {
                    Toast.makeText(ctx, "Start tracking location", Toast.LENGTH_LONG).show()
                    startLocationUpdates()
                }
            },
            when (playerWalking) {
                true -> ctx.getString(R.string.stop_walking)
                false -> ctx.getString(R.string.start_walking)
            },
            Modifier.align(Alignment.BottomCenter),
            when (playerWalking) {
                true -> buttonColorsWalking
                false -> buttonColorsPaused
            }
        )

        DistanceCounter(ctx, userDistance, Modifier.align(Alignment.BottomCenter))

        MapboxMap(
            Modifier.fillMaxSize(),
            mapViewportState = mapViewportState
        ) {
//            Add a layer to render circles (for the food)
            CircleLayer(
                sourceState = geoJsonSource,
                layerId = "pacman-food-layer",
            ) {
                circleColor = ColorValue(Color(0xFFFF73D6))
            }

//            One off effect, set up for maps
            MapEffect(Unit) { mapView ->
                mapView.mapboxMap.loadStyle(Style.MAPBOX_STREETS)

                val mapLoadedCallback = { mapLoaded: MapLoaded ->
                    LAYER_IDS += mapView.mapboxMap.styleLayers.map { layer -> layer.id }
                        .filter { layerId -> layerId.startsWith("road") }
                }

                mapView.mapboxMap.subscribeMapLoaded(mapLoadedCallback)

//                Add the users location to the map
                mapView.location.updateSettings {
                    locationPuck = locationIndicator
                    enabled = true
                    puckBearing = PuckBearing.HEADING
                    puckBearingEnabled = true
                }
                mapViewportState.transitionToFollowPuckState()
            }

//            Updating the food circles on the map at 3 second intervals
            MapEffect(playerWalking) { mapView ->
                while (playerWalking) {
                    delay(3000)

//                    Only calculate and render circles on the users viewable area of the map
                    val screenBox = ScreenBox(
                        ScreenCoordinate(0.0, 0.0),
                        ScreenCoordinate(mapView.width.toDouble(), mapView.height.toDouble())
                    )

//                    Get all the road geometry (LineStrings and MultiLineStrings)
                    val roadFeatures = mapView.mapboxMap.queryRenderedFeatures(
                        RenderedQueryGeometry(screenBox),
                        RenderedQueryOptions(LAYER_IDS, null)
                    )
                    val roadFeaturesResult = roadFeatures.getValueOrElse { emptyList() }

//                    Update source data
                    geoJsonSource.data =
                        GeoJSONData(FoodCalculator.getPointsFromRoadFeature(roadFeaturesResult))
                }
            }
        }
    }
}

@Composable
fun ResetCameraTargetButton(modifier: Modifier, onClick: () -> Unit) {
    FloatingActionButton(
        onClick = { onClick() },
        modifier = modifier
            .padding(top = 60.dp, end = 8.dp)
            .zIndex(5.0F)
            .size(42.dp)
    ) {
        Icon(
            painter = painterResource(
                id = R.drawable.location_crosshairs_svgrepo_com
            ),
            contentDescription = "Location target button",
            modifier = Modifier.size(33.dp)
        )
    }
}

@Composable
fun DistanceCounter(ctx: Context, distance: Float, modifier: Modifier) {
    Text(
        text = ctx.getString(R.string.distance, distance),
        modifier = modifier
            .padding(24.dp)
            .zIndex(5F),
        color = Color(0xFF000000),
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun StartWalkingButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier,
    buttonColors: ButtonColors
) {
    Button(
        onClick = { onClick() },
        modifier = modifier
            .padding(50.dp)
            .zIndex(5F)
            .size(height = 70.dp, width = 300.dp),
        colors = buttonColors
    ) {
        Text(
            text = text,
            fontSize = 18.sp
        )
    }
}


