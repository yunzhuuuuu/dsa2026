package org.example

data class Point(val x: Int, val y: Int)

data class Footprint(val width: Int = 1, val height: Int = 1) {
    init { require(width > 0 && height > 0) { "Object dimensions must be positive" } }
    override fun toString(): String = "${width}x${height}"
}

class GridMap private constructor(private val rows: List<String>) {
    val height: Int = rows.size
    val width: Int = rows.first().length

    fun isWalkable(point: Point): Boolean =
        point.x in 0 until width && point.y in 0 until height && rows[point.y][point.x] == '.'

    // The point is the fixed-orientation object's upper-left cell.
    fun fits(point: Point, footprint: Footprint): Boolean {
        if (point.x !in 0 until width || point.y !in 0 until height) return false
        if (footprint.width > width - point.x || footprint.height > height - point.y) return false
        for (y in point.y until point.y + footprint.height) {
            for (x in point.x until point.x + footprint.width) {
                if (rows[y][x] != '.') return false
            }
        }
        return true
    }

    fun walkableCount(): Int = rows.sumOf { row -> row.count { it == '.' } }

    fun neighbors(point: Point, footprint: Footprint = Footprint(), diagonals: Boolean = false): List<Point> {
        val north = Point(point.x, point.y - 1)
        val east = Point(point.x + 1, point.y)
        val south = Point(point.x, point.y + 1)
        val west = Point(point.x - 1, point.y)
        val cardinal = listOf(north, east, south, west).filter { fits(it, footprint) }
        if (!diagonals) return cardinal
        return buildList {
            addAll(cardinal)
            for (horizontal in listOf(west, east)) {
                for (vertical in listOf(north, south)) {
                    val destination = Point(horizontal.x, vertical.y)
                    // Both side placements must clear the swept rectangle.
                    if (horizontal in cardinal && vertical in cardinal && fits(destination, footprint)) {
                        add(destination)
                    }
                }
            }
        }
    }

    fun asText(path: List<Point> = emptyList(), start: Point? = null, goal: Point? = null): String {
        val route = path.toHashSet()
        return (0 until height).joinToString("\n") { y ->
            (0 until width).joinToString("") { x ->
                val point = Point(x, y)
                when {
                    point == start -> "S"
                    point == goal -> "G"
                    point in route -> "*"
                    else -> rows[y][x].toString()
                }
            }
        }
    }

    companion object {
        // '.' is walkable and '#' is blocked in our internal representation.
        fun fromRows(rows: List<String>): GridMap {
            require(rows.isNotEmpty() && rows.first().isNotEmpty()) { "Map must have cells" }
            require(rows.all { it.length == rows.first().length && it.all { cell -> cell == '.' || cell == '#' } }) {
                "Rows must have equal length and contain only '.' or '#'"
            }
            return GridMap(rows.toList())
        }

        fun fromMovingAi(text: String): GridMap {
            val lines = text.lineSequence().map(String::trimEnd).toList()
            require(lines.size >= 5 && lines[0] == "type octile") { "Expected a MovingAI octile map" }
            val height = lines[1].removePrefix("height ").toIntOrNull()
            val width = lines[2].removePrefix("width ").toIntOrNull()
            require(height != null && width != null && height > 0 && width > 0 && lines[3] == "map") {
                "Invalid map header"
            }
            val mapRows = lines.drop(4).filter { it.isNotEmpty() }
            require(mapRows.size == height && mapRows.all { it.length == width }) { "Map dimensions do not match header" }
            return fromRows(mapRows.map { row ->
                row.map { cell ->
                    when (cell) {
                        '.', 'G' -> '.'
                        '@', 'O', 'T' -> '#'
                        else -> error("Unsupported terrain '$cell'")
                    }
                }.joinToString("")
            })
        }
    }
}
