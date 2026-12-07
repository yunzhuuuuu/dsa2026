package org.example

import java.io.File

data class RouteConfig(val start: Point, val goal: Point)

/** Two CSV rows: start,x,y and goal,x,y. */
fun loadRouteConfig(file: File): RouteConfig {
    require(file.isFile) { "Missing route config: ${file.path}" }
    var start: Point? = null
    var goal: Point? = null
    file.readLines().forEachIndexed { index, raw ->
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith('#')) return@forEachIndexed
        val parts = line.split(',').map(String::trim)
        require(parts.size == 3) { "${file.name}:${index + 1}: expected kind,x,y" }
        val x = parts[1].toIntOrNull()
        val y = parts[2].toIntOrNull()
        require(x != null && y != null) { "${file.name}:${index + 1}: coordinates must be integers" }
        val point = Point(x, y)
        when (parts[0].lowercase()) {
            "start" -> {
                require(start == null) { "${file.name}:${index + 1}: duplicate start" }
                start = point
            }
            "goal" -> {
                require(goal == null) { "${file.name}:${index + 1}: duplicate goal" }
                goal = point
            }
            else -> throw IllegalArgumentException("${file.name}:${index + 1}: use start or goal")
        }
    }
    return RouteConfig(
        requireNotNull(start) { "${file.name}: add one start row" },
        requireNotNull(goal) { "${file.name}: add one goal row" }
    )
}
