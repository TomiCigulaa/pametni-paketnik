package com.example.pametnipaketnik.ui.routes

import Utility.RandomUtils
import algorithms.GA
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.*
import problems.TSP

data class RouteState(
    val running: Boolean = false,
    val message: String = "",
    val path: List<Int> = emptyList(),
    val points: List<Pair<Double, Double>> = emptyList(),
    val metres: Double = 0.0,
    val seconds: Double = 0.0,
    val completed: Boolean = false,
)

class RoutesViewModel(app: Application) : AndroidViewModel(app) {
    val state = MutableLiveData(RouteState())
    var data: RouteData? = null
    val selected = mutableSetOf<Int>()
    var population = "100"
    var crossover = "0.8"
    var mutation = "0.1"
    var budget = "126000"
    var time = false
    var query = ""
    var advancedExpanded = false
    private val stop = AtomicBoolean(false)

    init {
        viewModelScope.launch {
            try {
                data = withContext(Dispatchers.IO) { RouteData(app) }
                selected.addAll(data!!.stops.indices)
                state.value = RouteState(message = "Izberi paketnike in nastavitve.")
            } catch (e: Exception) {
                state.value = RouteState(message = "Podatkov ni mogoče prebrati: ${e.message}")
            }
        }
    }

    fun cancel() {
        stop.set(true)
    }

    fun run() {
        if (state.value?.running == true) return
        try {
            val source = requireNotNull(data) { "Podatki še niso naloženi." }
            val ids = selected.sorted()
            require(ids.size >= 2) { "Izberi vsaj dve lokaciji." }
            val pop = population.toInt()
            val cr = crossover.replace(',', '.').toDouble()
            val pm = mutation.replace(',', '.').toDouble()
            val fes = budget.toInt()
            require(pop in 2..10000 && fes in pop..10000000) {
                "Populacija mora biti 2–10000, maxFes pa med populacijo in 10000000."
            }
            require(cr.isFinite() && pm.isFinite() && cr in 0.0..1.0 && pm in 0.0..1.0) {
                "Verjetnosti morata biti med 0 in 1."
            }
            val ga = GA(pop, cr, pm)
            val mode = if (time) "duration" else "distance"
            stop.set(false)
            state.value = RouteState(running = true, message = "Priprava iskanja …")
            viewModelScope.launch {
                try {
                    val result =
                        withContext(Dispatchers.Default) {
                            val problem = TSP(source.submatrix(ids, time), fes)
                            RandomUtils.setSeedFromTime()
                            val seed = RandomUtils.getSeed()
                            var last = 0L
                            val best =
                                ga.execute(
                                    problem,
                                    { tour ->
                                        val now = System.currentTimeMillis()
                                        if (now - last > 80) {
                                            last = now
                                            state.postValue(
                                                RouteState(
                                                    true,
                                                    "${problem.numberOfEvaluations} / $fes · najboljša vrednost ${"%.0f".format(tour.distance)}",
                                                    tour.path.map { ids[it] },
                                                )
                                            )
                                        }
                                    },
                                    { stop.get() },
                                )
                            if (stop.get()) RouteState(message = "Iskanje preklicano.")
                            else {
                                requireNotNull(best)
                                val path = best.path.map { ids[it] }
                                var metres = 0.0
                                var seconds = 0.0
                                val points = mutableListOf<Pair<Double, Double>>()
                                path.indices.forEach { i ->
                                    if (stop.get())
                                        return@withContext RouteState(
                                            message = "Iskanje preklicano."
                                        )
                                    val leg = source.leg(mode, path[i], path[(i + 1) % path.size])
                                    metres += leg.distance
                                    seconds += leg.duration
                                    points.addAll(leg.points)
                                }
                                RouteState(
                                    message =
                                        "${if(mode == "distance") "Optimizacija kilometrov" else "Optimizacija časa"}\n${problem.numberOfEvaluations} ovrednotenj · seme $seed",
                                    path = path,
                                    points = points,
                                    metres = metres,
                                    seconds = seconds,
                                    completed = true,
                                )
                            }
                        }
                    state.value = result
                } catch (e: Exception) {
                    state.value = RouteState(message = "Izračun ni uspel: ${e.message}")
                }
            }
        } catch (e: Exception) {
            state.value = RouteState(message = e.message ?: "Preveri nastavitve.")
        }
    }

    override fun onCleared() {
        stop.set(true)
        super.onCleared()
    }
}
