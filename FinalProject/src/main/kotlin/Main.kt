package org.example

import java.io.File
import javax.imageio.ImageIO

fun main(args: Array<String>) {
    when (args.toList()) {
        emptyList<String>() -> runDemo()
        listOf("--gui") -> launchViewer()
        listOf("--benchmark") -> runBenchmarks()
        else -> error("Usage: no arguments, --gui, or --benchmark")
    }
}

private fun runDemo() {
    val map = loadBostonMap("Boston_0_256")
    val (start, goal) = loadRouteConfig(File("config/boston.csv"))
    println("Boston_0_256: ${map.walkableCount()} walkable cells")
    println("start=$start, goal=$goal")
    val examples = listOf(
        Triple(SearchMode.DIJKSTRA, Footprint(1, 1), "boston-dijkstra.png"),
        Triple(SearchMode.ASTAR_MANHATTAN, Footprint(1, 1), "boston-astar-manhattan.png"),
        Triple(SearchMode.ASTAR_EUCLIDEAN, Footprint(1, 1), "boston-astar-euclidean.png"),
        Triple(SearchMode.ASTAR_MANHATTAN, Footprint(3, 2), "boston-astar-manhattan-3x2.png"),
        Triple(SearchMode.ASTAR_MANHATTAN, Footprint(6, 4), "boston-astar-manhattan-6x4.png")
    )
    for ((mode, footprint, filename) in examples) {
        if (!map.fits(start, footprint) || !map.fits(goal, footprint)) {
            println("$mode $footprint: object does not fit at an endpoint")
            continue
        }
        val result = findRoute(map, start, goal, footprint, mode)
        val imageFile = File("output/$filename")
        imageFile.parentFile.mkdirs()
        ImageIO.write(renderMap(map, result, start, goal, footprint), "png", imageFile)
        println("$mode $footprint: steps=${result?.steps ?: "unreachable"}, " +
            "cost=${result?.cost ?: "n/a"}, explored=${result?.explored?.size ?: "n/a"}, image=${imageFile.absolutePath}")
    }
    println("Use --gui to change map, method, object size, and endpoints; use --benchmark for comparisons.")
}
