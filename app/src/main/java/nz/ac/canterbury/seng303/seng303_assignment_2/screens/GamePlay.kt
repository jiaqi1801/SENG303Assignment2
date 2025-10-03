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
import com.mapbox.geojson.Feature
import com.mapbox.geojson.LineString
import com.mapbox.geojson.MultiLineString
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
import nz.ac.canterbury.seng303.seng303_assignment_2.util.FoodCalculator
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationPermission
import nz.ac.canterbury.seng303.seng303_assignment_2.util.LocationProvider

var LAYER_IDS = emptyList<String>()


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
//            Add a layer to render circles (for the food)
            CircleLayer(
                sourceState = geoJsonSource,
                layerId = "my-circle-layer",
            ) {
                circleColor = ColorValue(Color(0xFFFF73D6))
            }

//            One off effect, set up for maps
            MapEffect(Unit) { mapView ->
                mapView.mapboxMap.loadStyle(Style.MAPBOX_STREETS)

                val mapLoadedCallback = { mapLoaded: MapLoaded ->
                    LAYER_IDS += mapView.mapboxMap.styleLayers.map { layer -> layer.id }.filter { layerId -> layerId.startsWith("road") }
                }
                mapView.mapboxMap.subscribeMapLoaded(mapLoadedCallback)

//                Add the users location to the map
                mapView.location.updateSettings {
                    locationPuck = locationIndicator
                    enabled = true
                    puckBearing = PuckBearing.HEADING
                    puckBearingEnabled = true
                }
                mapView.location.addOnIndicatorPositionChangedListener { usersCurrentLocation = it }
                mapViewportState.transitionToFollowPuckState()
            }

//            Updating the food circles on the map at 3 second intervals
            MapEffect(Unit) { mapView ->
                while (true) {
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

//                    Initialise a list to hold all the Points where the circles will go and fill
//                    with Point Features to be added to the GeoJSON data
                    val foodFeatures = emptyList<Feature>().toMutableList()
                    roadFeaturesResult.forEach { feature ->
                        val geometry = feature.queriedFeature.feature.geometry()
                        when (geometry) {
                            is LineString -> {
                                val foodFeatureCollection = FoodCalculator.samplePointsFromLineString(geometry)
                                foodFeatures += foodFeatureCollection
                            }
                            is MultiLineString -> {
                                geometry.lineStrings().forEach { lineString ->
                                    val foodFeatureCollection = FoodCalculator.samplePointsFromLineString(lineString)
                                    foodFeatures += foodFeatureCollection
                                }
                            }
                        }
                    }
//                    Update source data
                    geoJsonSource.data = GeoJSONData(foodFeatures)
                }
            }
        }
    }
}


