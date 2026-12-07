package org.example

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RouteConfigTest {
    private fun configFile(content: String): File = File.createTempFile("route-config-", ".csv").also {
        it.writeText(content)
        it.deleteOnExit()
    }

    @Test
    fun readsStartAndGoal() {
        val file = configFile("# example\nstart,0,0\ngoal,8,8\n")
        val config = loadRouteConfig(file)
        assertEquals(Point(0, 0), config.start)
        assertEquals(Point(8, 8), config.goal)
    }

    @Test
    fun reportsInvalidRows() {
        assertFailsWith<IllegalArgumentException> {
            loadRouteConfig(configFile("start,0,0\nstart,1,1\ngoal,2,2\n"))
        }
        assertFailsWith<IllegalArgumentException> {
            loadRouteConfig(configFile("start,0,0\ngoal,no,2\n"))
        }
        assertFailsWith<IllegalArgumentException> {
            loadRouteConfig(configFile("start,0,0\ngoal,2,2\nextra,1,1\n"))
        }
    }
}
