package org.example

data class Point(val x: Int, val y: Int)

class GridMap private constructor(private val rows: List<String>) {
    val height: Int = rows.size
    val width: Int = rows.first().length

    fun isWalkable(point: Point): Boolean =
        point.x in 0 until width && point.y in 0 until height && rows[point.y][point.x] == '.'

    fun walkableCount(): Int = rows.sumOf { row -> row.count { it == '.' } }

    fun neighbors(point: Point): List<Point> = listOf(
        Point(point.x, point.y - 1), Point(point.x + 1, point.y),
        Point(point.x, point.y + 1), Point(point.x - 1, point.y)
    ).filter(::isWalkable)

    fun asText(
        path: List<Point> = emptyList(), start: Point? = null, goal: Point? = null,
        stops: List<Point> = emptyList()
    ): String {
        val route = path.toHashSet()
        return (0 until height).joinToString("\n") { y ->
            (0 until width).joinToString("") { x ->
                val point = Point(x, y)
                when {
                    point == start -> "S"
                    point == goal -> "G"
                    point in stops -> (stops.indexOf(point) + 1).toString()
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

        fun warehouseSketch(): GridMap {
            val cells = Array(22) { CharArray(36) { '.' } }
            for (y in cells.indices) for (x in cells[y].indices) {
                if (x == 0 || y == 0 || x == 35 || y == 21) cells[y][x] = '#'
            }
            fun shelf(left: Int, top: Int, right: Int, bottom: Int) {
                for (y in top..bottom) for (x in left..right) cells[y][x] = '#'
            }
            // An offset arrangement of shelves, a divider with two doors, and a packing area.
            shelf(3, 3, 7, 6)
            shelf(10, 2, 13, 7)
            shelf(4, 10, 6, 15)
            shelf(9, 12, 13, 17)
            shelf(21, 2, 28, 4)
            shelf(24, 7, 26, 13)
            shelf(30, 7, 32, 11)
            shelf(20, 15, 23, 18)
            shelf(28, 16, 33, 19)
            for (y in 1..20) if (y != 5 && y != 16) cells[y][17] = '#'
            for (x in 18..34) if (x != 21 && x != 29 && x != 34) cells[9][x] = '#'
            return fromRows(cells.map { String(it) })
        }
    }
}
