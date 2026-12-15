package org.example

import java.io.File
import java.util.Locale
import kotlin.math.abs

private data class Measurement(val mode: SearchMode, val result: SearchResult?, val milliseconds: Double)

fun runBenchmarks() {
    val config = loadRouteConfig(File("config/boston.csv"))
    val footprints = listOf(Footprint(1, 1), Footprint(3, 2), Footprint(6, 4))
    val csv = mutableListOf("map,start_x,start_y,goal_x,goal_y,object,method,steps,cost,explored,milliseconds,status")
    for (name in bostonMapNames) {
        val map = loadBostonMap(name)
        val required = footprints.last()
        val start = nearestFit(map, config.start, required)
        val goal = nearestFit(map, config.goal, required)
        require(start.x < goal.x && start.y < goal.y) { "Expected upper-left start and lower-right goal on $name" }
        for (footprint in footprints) {
            val methods = SearchMode.entries
            val timings = methods.associateWith { mutableListOf<Double>() }
            val outcomes = mutableMapOf<SearchMode, SearchResult?>()
            // Two warmups, then each method runs first twice in six timed rounds.
            repeat(8) { round ->
                for (offset in methods.indices) {
                    val mode = methods[(round + offset) % methods.size]
                    val started = System.nanoTime()
                    val result = findRoute(map, start, goal, footprint, mode)
                    val ms = (System.nanoTime() - started) / 1_000_000.0
                    if (round >= 2) timings.getValue(mode).add(ms)
                    outcomes[mode] = result
                }
            }
            val runs = methods.map { mode ->
                val sorted = timings.getValue(mode).sorted()
                Measurement(mode, outcomes[mode], (sorted[2] + sorted[3]) / 2)
            }
            val baseline = outcomes[SearchMode.DIJKSTRA]?.cost
            val euclidean = outcomes[SearchMode.ASTAR_EUCLIDEAN]?.cost
            require(baseline == euclidean || (baseline != null && euclidean != null && abs(baseline - euclidean) < 1e-8)) {
                "Eight-direction methods disagree on $name $footprint"
            }
            for (run in runs) {
                csv += listOf(
                    name, start.x, start.y, goal.x, goal.y, footprint,
                    run.mode.name, run.result?.steps ?: "", run.result?.cost ?: "", run.result?.explored?.size ?: "",
                    "%.3f".format(Locale.US, run.milliseconds), if (run.result == null) "unreachable" else "found"
                ).joinToString(",")
            }
        }
        println("Benchmarked $name")
    }
    val resultDir = File("results").apply { mkdirs() }
    File(resultDir, "benchmark.csv").writeText(csv.joinToString("\n", postfix = "\n"))

}

private fun nearestFit(map: GridMap, target: Point, footprint: Footprint): Point {
    var best: Point? = null
    var bestDistance = Int.MAX_VALUE
    for (y in 0 until map.height) for (x in 0 until map.width) {
        val point = Point(x, y)
        if (!map.fits(point, footprint)) continue
        val distance = abs(x - target.x) + abs(y - target.y)
        if (distance < bestDistance) {
            best = point
            bestDistance = distance
        }
    }
    return requireNotNull(best) { "No place fits $footprint on this map" }
}
