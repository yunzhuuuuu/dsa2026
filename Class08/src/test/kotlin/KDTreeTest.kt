import kotlin.math.abs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class KDTreeTest {
    @Test
    fun emptyAndOnePoint() {
        assertNull(KDTree(emptyList()).nearestNeighbor(doubleArrayOf(1.0)))
        assertNull(bruteForceNearest(emptyList(), doubleArrayOf(1.0)))
        assertContentEquals(doubleArrayOf(2.0, 3.0),
            KDTree(listOf(doubleArrayOf(2.0, 3.0))).nearestNeighbor(doubleArrayOf(9.0, 9.0)))
    }

    @Test
    fun crossesSplitWhenCloserPointIsOnFarSide() {
        val points = listOf(
            doubleArrayOf(1.0, 0.0),
            doubleArrayOf(4.0, 10.0),
            doubleArrayOf(4.2, 0.0),
        )
        assertContentEquals(doubleArrayOf(4.2, 0.0),
            KDTree(points).nearestNeighbor(doubleArrayOf(3.9, 0.0)))
    }

    @Test
    fun agreesWithBruteForceInSeveralDimensionsWithDuplicateCoordinates() {
        val random = Random(123)
        for (dimension in listOf(1, 2, 3, 8)) {
            val points = List(150) { DoubleArray(dimension) { random.nextInt(-5, 6).toDouble() } }
            val tree = KDTree(points)
            repeat(100) {
                val query = DoubleArray(dimension) { random.nextDouble(-6.0, 6.0) }
                val expected = squaredDistanceForTest(bruteForceNearest(points, query)!!, query)
                val actual = squaredDistanceForTest(tree.nearestNeighbor(query)!!, query)
                assertTrue(abs(expected - actual) < 1e-9, "dimension=$dimension query=${query.toList()}")
            }
        }
    }

    @Test
    fun validatesDimensionsAndCopiesStoredPoints() {
        assertFailsWith<IllegalArgumentException> {
            KDTree(listOf(doubleArrayOf(1.0), doubleArrayOf(2.0, 3.0)))
        }
        val point = doubleArrayOf(1.0, 2.0)
        val tree = KDTree(listOf(point))
        point[0] = 99.0
        assertContentEquals(doubleArrayOf(1.0, 2.0), tree.nearestNeighbor(doubleArrayOf(0.0, 0.0)))
        assertFailsWith<IllegalArgumentException> { tree.nearestNeighbor(doubleArrayOf(1.0)) }
        assertEquals(3, runExperiment(2, 10).toList().size)
    }

    private fun squaredDistanceForTest(a: DoubleArray, b: DoubleArray): Double =
        a.indices.sumOf { (a[it] - b[it]) * (a[it] - b[it]) }
}
