package nz.ac.canterbury.seng303.seng303_assignment_2.screens

import android.Manifest
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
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
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationProvider


@OptIn(MapboxExperimental::class)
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

    var usersCurrentLocation by remember { mutableStateOf<Point?>(null) }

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

//  ============================================ UI ============================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .border(BorderStroke(1.dp, Color.Gray))
    ) {
        MapboxMap(
            Modifier.fillMaxSize(),
            mapViewportState = mapViewportState
        ) {

            CircleLayer(
                sourceState = geoJsonSource,
                layerId = "my-circle-layer",
            ) {
                circleColor = ColorValue(Color(0xffff0000))
            }
            MapEffect(Unit) { mapView ->


                val mapLoadedCallback = { mapLoaded: MapLoaded ->
                    val style = mapView.mapboxMap.style
//                    Toast.makeText(ctx, "Style: $style", Toast.LENGTH_SHORT).show()

                    style?.let {
                        val layers = it.styleLayers
                        layers.forEach { layer ->
//                            Toast.makeText(ctx, "MapboxLayers Layer ID: ${layer.id}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                mapView.mapboxMap.loadStyle(Style.MAPBOX_STREETS)

                mapView.mapboxMap.subscribeMapLoaded(mapLoadedCallback as (MapLoaded) -> Unit)

                mapView.location.updateSettings {
                    locationPuck = locationIndicator
                    enabled = true
                    puckBearing = PuckBearing.HEADING
                    puckBearingEnabled = true
                }
                mapView.location.addOnIndicatorPositionChangedListener { usersCurrentLocation = it }
                mapViewportState.transitionToFollowPuckState()
            }
            MapEffect(Unit) { mapView ->
                while (true) {
                    delay(1500)

                    val roadLayerId = "road-street"

                    val screenBox = ScreenBox(
                        ScreenCoordinate(0.0, 0.0),
                        ScreenCoordinate(mapView.width.toDouble(), mapView.height.toDouble())
                    )

                    val roadFeatures = mapView.mapboxMap.queryRenderedFeatures(
                        RenderedQueryGeometry(screenBox),
                        RenderedQueryOptions(listOf(roadLayerId), null)
                    )

                    val roadFeaturesResult = roadFeatures.getValueOrElse { emptyList() }

                    roadFeaturesResult.forEach { feature ->
                        val geometry = feature.queriedFeature.feature.geometry()
                        Toast.makeText(ctx, "Got geo: $geometry", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}


