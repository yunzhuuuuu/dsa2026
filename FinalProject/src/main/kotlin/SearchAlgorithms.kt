package org.example

import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.hypot

private val diagonalCost = kotlin.math.sqrt(2.0)

private fun moveCost(from: Point, to: Point) =
    if (from.x != to.x && from.y != to.y) diagonalCost else 1.0

data class SearchResult(val path: List<Point>, val explored: List<Point>, val cost: Double) {
    val steps: Int get() = path.size - 1
}

fun dijkstra(map: GridMap, start: Point, goal: Point): SearchResult? {
    require(map.isWalkable(start) && map.isWalkable(goal)) { "Start and goal must be walkable" }
    data class Entry(val point: Point, val distance: Double)
    val to_visit = PriorityQueue(compareBy<Entry> { it.distance }.thenBy { it.point.y }.thenBy { it.point.x })
    val distance = mutableMapOf(start to 0.0)
    val previous = mutableMapOf<Point, Point>()
    val visited = mutableListOf<Point>()
    to_visit.add(Entry(start, 0.0))

    while (to_visit.isNotEmpty()) {
        val current = to_visit.remove()
        if (current.distance != distance[current.point]) continue // Old queue entry.
        visited.add(current.point)
        if (current.point == goal) {
            val path = mutableListOf(goal)
            while (path.last() != start) path.add(previous.getValue(path.last()))
            path.reverse()
            return SearchResult(path, visited, current.distance)
        }
        for (neighbor in map.neighbors(current.point, diagonals = true)) {
            val nextDistance = current.distance + moveCost(current.point, neighbor)
            if (nextDistance < (distance[neighbor] ?: Double.POSITIVE_INFINITY)) {
                distance[neighbor] = nextDistance
                previous[neighbor] = current.point
                to_visit.add(Entry(neighbor, nextDistance))
            }
        }
    }
    return null
}

enum class SearchMode(val label: String) {
    DIJKSTRA("Dijkstra"),
    ASTAR_MANHATTAN("A* Manhattan"),
    ASTAR_EUCLIDEAN("A* Euclidean");

    override fun toString(): String = label
}

/** Minimum-cost search for a fixed, axis-aligned footprint. */
fun findRoute(
    map: GridMap, start: Point, goal: Point,
    footprint: Footprint = Footprint(), mode: SearchMode = SearchMode.DIJKSTRA
): SearchResult? {
    require(map.fits(start, footprint)) { "Object does not fit at start $start" }
    require(map.fits(goal, footprint)) { "Object does not fit at goal $goal" }

    data class Entry(val point: Point, val distance: Double, val priority: Double)
    fun heuristic(point: Point): Double {
        val dx = abs(point.x - goal.x)
        val dy = abs(point.y - goal.y)
        return when (mode) {
            SearchMode.DIJKSTRA -> 0.0
            SearchMode.ASTAR_MANHATTAN -> (dx + dy).toDouble()
            SearchMode.ASTAR_EUCLIDEAN -> hypot(dx.toDouble(), dy.toDouble())
        }
    }

    val frontier = PriorityQueue(
        compareBy<Entry> { it.priority }
            .thenByDescending { it.distance }
            .thenBy { it.point.y }
            .thenBy { it.point.x }
    )
    val distances = DoubleArray(map.width * map.height) { Double.POSITIVE_INFINITY }
    val previous = IntArray(distances.size) { -1 }
    val settled = BooleanArray(distances.size)
    val explored = mutableListOf<Point>()
    fun index(point: Point): Int = point.y * map.width + point.x
    fun point(index: Int): Point = Point(index % map.width, index / map.width)
    distances[index(start)] = 0.0
    frontier.add(Entry(start, 0.0, heuristic(start)))

    while (frontier.isNotEmpty()) {
        val current = frontier.remove()
        val currentIndex = index(current.point)
        if (settled[currentIndex] || current.distance != distances[currentIndex]) continue
        settled[currentIndex] = true
        explored.add(current.point)

        if (current.point == goal) {
            val path = mutableListOf<Point>()
            var step = currentIndex
            while (step >= 0) {
                path.add(point(step))
                step = previous[step]
            }
            path.reverse()
            return SearchResult(path, explored, current.distance)
        }

        for (neighbor in map.neighbors(current.point, footprint, diagonals = mode != SearchMode.ASTAR_MANHATTAN)) {
            val neighborIndex = index(neighbor)
            val nextDistance = current.distance + moveCost(current.point, neighbor)
            if (!settled[neighborIndex] && nextDistance < distances[neighborIndex]) {
                distances[neighborIndex] = nextDistance
                previous[neighborIndex] = currentIndex
                frontier.add(Entry(neighbor, nextDistance, nextDistance + heuristic(neighbor)))
            }
        }
    }
    return null
}
