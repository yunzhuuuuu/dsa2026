package org.example

import java.util.PriorityQueue

data class SearchResult(val path: List<Point>, val explored: List<Point>) {
    val steps: Int get() = path.size - 1
}

fun dijkstra(map: GridMap, start: Point, goal: Point): SearchResult? {
    require(map.isWalkable(start) && map.isWalkable(goal)) { "Start and goal must be walkable" }
    data class Entry(val point: Point, val distance: Int)
    val frontier = PriorityQueue(compareBy<Entry> { it.distance }.thenBy { it.point.y }.thenBy { it.point.x })
    val distance = mutableMapOf(start to 0)
    val previous = mutableMapOf<Point, Point>()
    val explored = mutableListOf<Point>()
    frontier.add(Entry(start, 0))

    while (frontier.isNotEmpty()) {
        val current = frontier.remove()
        if (current.distance != distance[current.point]) continue // Old queue entry.
        explored.add(current.point)
        if (current.point == goal) {
            val path = mutableListOf(goal)
            while (path.last() != start) path.add(previous.getValue(path.last()))
            path.reverse()
            return SearchResult(path, explored)
        }
        for (neighbor in map.neighbors(current.point)) {
            val nextDistance = current.distance + 1
            if (nextDistance < (distance[neighbor] ?: Int.MAX_VALUE)) {
                distance[neighbor] = nextDistance
                previous[neighbor] = current.point
                frontier.add(Entry(neighbor, nextDistance))
            }
        }
    }
    return null
}
