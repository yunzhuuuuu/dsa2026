package org.example

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchTest {
    @Test
    fun diagonalCostAndCornerClearance() {
        val start = Point(0, 0)
        val goal = Point(1, 1)
        val open = GridMap.fromRows(listOf("...", "...", "..."))
        val diagonal = kotlin.math.sqrt(2.0)
        assertEquals(diagonal, dijkstra(open, start, goal)!!.cost, 1e-10)
        val footprint = Footprint(2, 2)
        for (mode in SearchMode.entries) {
            val cost = findRoute(open, start, goal, footprint, mode)!!.cost
            assertEquals(if (mode == SearchMode.ASTAR_MANHATTAN) 2.0 else diagonal, cost, 1e-10)
            val corner = GridMap.fromRows(listOf("..#", "...", "..."))
            assertEquals(2.0, findRoute(corner, start, goal, footprint, mode)!!.cost, 1e-10)
        }
    }

    @Test
    fun bothHeuristicsMatchDijkstraOnDetour() {
        val map = GridMap.fromRows(listOf(".....", ".###.", "....."))
        val start = Point(0, 1)
        val goal = Point(4, 1)
        val results = SearchMode.entries.map { findRoute(map, start, goal, mode = it)!! }
        assertEquals(listOf(6, 6, 6), results.map { it.steps })
        assertEquals(dijkstra(map, start, goal)!!.steps, results.first().steps)
        assertTrue(results.all { it.path.all(map::isWalkable) })
    }

    @Test
    fun objectCannotSqueezeThroughOneCellOpening() {
        val map = GridMap.fromRows(listOf(
            "#########", "#...#...#", "#.......#", "#...#...#", "#...#...#", "#########"
        ))
        val start = Point(1, 1)
        val goal = Point(5, 1)
        assertTrue(findRoute(map, start, goal, Footprint(1, 1)) != null)
        for (mode in SearchMode.entries) {
            assertNull(findRoute(map, start, goal, Footprint(3, 2), mode))
        }
    }

    @Test
    fun everyStepHasFullFootprintClearance() {
        val map = GridMap.fromRows(listOf("........", ".##.....", "........", "........"))
        val footprint = Footprint(2, 2)
        val start = Point(3, 0)
        val goal = Point(6, 2)
        val results = SearchMode.entries.map { findRoute(map, start, goal, footprint, it)!! }
        assertEquals(listOf(3, 5, 3), results.map { it.steps })
        assertTrue(results.all { result -> result.path.all { map.fits(it, footprint) } })
    }

    @Test
    fun invalidFootprintsAndEndpointsAreRejected() {
        val map = GridMap.fromRows(listOf("..#", "..."))
        assertFailsWith<IllegalArgumentException> { Footprint(0, 1) }
        assertFailsWith<IllegalArgumentException> { findRoute(map, Point(1, 0), Point(0, 0), Footprint(2, 1)) }
    }

    @Test
    fun allPlannedBostonFilesLoad() {
        val expected = mapOf(
            "Boston_0_256" to 47_768, "Boston_1_256" to 48_286,
            "Boston_2_256" to 48_617
        )
        for ((name, walkable) in expected) {
            val map = GridMap.fromMovingAi(File("data/$name.map").readText())
            assertEquals(name.substringAfterLast('_').toInt(), map.width)
            assertEquals(map.width, map.height)
            assertEquals(walkable, map.walkableCount())
        }
    }

    @Test
    fun realBostonNarrowPassageBlocksLargerObject() {
        val map = GridMap.fromMovingAi(File("data/Boston_0_256.map").readText())
        val start = Point(241, 84)
        val goal = Point(243, 86)
        val large = Footprint(3, 2)
        assertTrue(map.fits(start, large) && map.fits(goal, large))
        assertTrue(findRoute(map, start, goal, Footprint(1, 1)) != null)
        assertNull(findRoute(map, start, goal, large))
    }
}
