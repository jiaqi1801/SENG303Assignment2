package nz.ac.canterbury.seng303.seng303_assignment_2.util

import com.mapbox.geojson.Feature
import com.mapbox.geojson.LineString
import com.mapbox.turf.TurfConstants
import com.mapbox.turf.TurfMeasurement

class FoodCalculator() {
    
//    Spacing between foods in metres
    private val INTERVAL_M = 30

    companion object {
        fun samplePointsFromLineString(lineString: LineString): List<Feature> {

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
                        distance / 1000.0, // km
                        TurfConstants.UNIT_KILOMETERS
                    )
                    sampledPoints.add(Feature.fromGeometry(point))
                    distance += instance.INTERVAL_M
                }
                remaining = instance.INTERVAL_M - (segment % instance.INTERVAL_M)
            }

            return sampledPoints
        }
    }

}