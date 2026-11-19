package org.example

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DijkstraTest {
    @Test
    fun findsShortestDetour() {
        val map = GridMap.fromRows(listOf(".....", ".###.", "....."))
        val result = dijkstra(map, Point(0, 1), Point(4, 1))!!
        assertEquals(6, result.steps)
        assertEquals(Point(0, 1), result.path.first())
        assertEquals(Point(4, 1), result.path.last())
        assertTrue(result.path.zipWithNext().all { (a, b) ->
            kotlin.math.abs(a.x - b.x) + kotlin.math.abs(a.y - b.y) == 1
        })
    }

    @Test
    fun handlesSamePointAndUnreachableGoal() {
        val map = GridMap.fromRows(listOf(".#.", "###", ".#."))
        assertEquals(0, dijkstra(map, Point(0, 0), Point(0, 0))!!.steps)
        assertNull(dijkstra(map, Point(0, 0), Point(2, 0)))
    }

    @Test
    fun rejectsBlockedEndpoints() {
        val map = GridMap.fromRows(listOf(".#"))
        assertFailsWith<IllegalArgumentException> { dijkstra(map, Point(1, 0), Point(0, 0)) }
    }

    @Test
    fun parsesMovingAiHeaderAndTerrain() {
        val map = GridMap.fromMovingAi("type octile\nheight 2\nwidth 3\nmap\n.G@\nOT.\n")
        assertEquals(3, map.walkableCount())
        assertTrue(map.isWalkable(Point(1, 0)))
        assertFailsWith<IllegalArgumentException> {
            GridMap.fromMovingAi("type octile\nheight 2\nwidth 3\nmap\n...\n")
        }
    }

    @Test
    fun loadsBostonMap() {
        val map = GridMap.fromMovingAi(File("data/Boston_0_256.map").readText())
        assertEquals(256, map.width)
        assertEquals(256, map.height)
        assertEquals(47_768, map.walkableCount())
        assertTrue(map.isWalkable(Point(20, 25)))
        assertTrue(map.isWalkable(Point(225, 220)))
    }
}
