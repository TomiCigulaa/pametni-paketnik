package com.example.pametnipaketnik.ui.routes

import android.content.Context
import org.json.JSONObject
import problems.TSP

data class Stop(
    val id: Int,
    val city: String,
    val address: String,
    val lat: Double,
    val lon: Double,
)

data class RoadLeg(
    val distance: Double,
    val duration: Double,
    val points: List<Pair<Double, Double>>,
)

class RouteData(private val context: Context) {
    val stops: List<Stop>
    val distance: Array<DoubleArray>
    val duration: Array<DoubleArray>
    private val cache = android.util.LruCache<String, JSONObject>(2)

    init {
        val json =
            JSONObject(
                context.assets.open("routes/data.json").bufferedReader().use { it.readText() }
            )
        val items = json.getJSONArray("locations")
        stops =
            (0 until items.length()).map { i ->
                val s = items.getJSONObject(i)
                Stop(
                    s.getInt("id"),
                    s.getString("city"),
                    s.getString("address"),
                    s.getDouble("lat"),
                    s.getDouble("lon"),
                )
            }
        distance = TSP.read(context.assets.open("routes/distance.tsp"))
        duration = TSP.read(context.assets.open("routes/duration.tsp"))
        require(stops.size == distance.size && stops.size == duration.size)
    }

    fun leg(mode: String, from: Int, to: Int): RoadLeg {
        val key = "$mode-$from"
        val roads =
            cache.get(key)
                ?: JSONObject(
                        java.util.zip
                            .GZIPInputStream(context.assets.open("routes/$key.roads"))
                            .bufferedReader()
                            .use { it.readText() }
                    )
                    .also { cache.put(key, it) }
        val leg = roads.getJSONObject("$from-$to")
        val coords = leg.getJSONArray("coordinates")
        return RoadLeg(
            leg.getDouble("distance"),
            leg.getDouble("duration"),
            (0 until coords.length()).map {
                val p = coords.getJSONArray(it)
                Pair(p.getDouble(1), p.getDouble(0))
            },
        )
    }

    fun submatrix(indices: List<Int>, time: Boolean): Array<DoubleArray> {
        val source = if (time) duration else distance
        return Array(indices.size) { i ->
            DoubleArray(indices.size) { j -> source[indices[i]][indices[j]] }
        }
    }
}
