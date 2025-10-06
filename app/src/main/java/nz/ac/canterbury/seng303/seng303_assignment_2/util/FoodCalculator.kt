package nz.ac.canterbury.seng303.seng303_assignment_2.util

import com.mapbox.geojson.Feature
import com.mapbox.geojson.LineString
import com.mapbox.geojson.MultiLineString
import com.mapbox.maps.QueriedRenderedFeature
import com.mapbox.turf.TurfConstants
import com.mapbox.turf.TurfMeasurement

/**
 * Provides methods to calculate the locations of pacman food/pellets on the map, and
 * converts them into Features.
 */
class FoodCalculator() {

    //    Spacing between foods in metres
    private val INTERVAL_M = 30

    companion object {
        private fun samplePointsFromLineString(lineString: LineString): List<Feature> {
            val instance = FoodCalculator()

            val coordinates = lineString.coordinates()
            if (coordinates.size < 2) return emptyList()

            val sampledPoints = mutableListOf<Feature>()
            var remaining = 0.0

            for (i in 0 until coordinates.size - 1) {
                val start = coordinates[i]
                val end = coordinates[i + 1]
                val segment = TurfMeasurement.length(lineString, TurfConstants.UNIT_METERS)

                var distance = remaining
                while (distance < segment) {
                    val point = TurfMeasurement.along(
                        LineString.fromLngLats(listOf(start, end)),
                        distance,
                        TurfConstants.UNIT_METERS
                    )
                    sampledPoints.add(Feature.fromGeometry(point))
                    distance += instance.INTERVAL_M
                }
                remaining = instance.INTERVAL_M - (segment % instance.INTERVAL_M)
            }

            return sampledPoints
        }

        fun getPointsFromRoadFeature(roadFeaturesResult: List<QueriedRenderedFeature>): List<Feature> {
            val foodFeatures = emptyList<Feature>().toMutableList()

            roadFeaturesResult.forEach { feature ->
                val geometry = feature.queriedFeature.feature.geometry()
                when (geometry) {
                    is LineString -> {
                        val foodFeatureCollection =
                            samplePointsFromLineString(geometry)
                        foodFeatures += foodFeatureCollection
                    }

                    is MultiLineString -> {
                        geometry.lineStrings().forEach { lineString ->
                            val foodFeatureCollection =
                                samplePointsFromLineString(lineString)
                            foodFeatures += foodFeatureCollection
                        }
                    }
                }
            }
            return foodFeatures
        }
    }

}