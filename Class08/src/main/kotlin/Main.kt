import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.nanoseconds

private const val NUM_QUERIES = 1_000

private fun squaredDistance(a: DoubleArray, b: DoubleArray): Double {
    var sum = 0.0
    for (i in a.indices) {
        val difference = a[i] - b[i]
        sum += difference * difference
    }
    return sum
}

/** Finds the nearest point by checking every point. Returns null for an empty list. */
fun bruteForceNearest(points: List<DoubleArray>, query: DoubleArray): DoubleArray? {
    var nearest: DoubleArray? = null
    var bestDistance = Double.POSITIVE_INFINITY
    for (point in points) {
        require(point.size == query.size) { "Points and query must have the same dimension" }
        val distance = squaredDistance(point, query)
        if (distance < bestDistance) {
            bestDistance = distance
            nearest = point
        }
    }
    return nearest?.copyOf()
}

/**
 * A balanced k-d tree for exact Euclidean nearest-neighbor search.
 *
 * Construction copies the points, sorts each subtree by its current axis,
 * and stores the median at its root. Axes cycle from 0 to k - 1.
 * Build time is O(n log² n), storage O(n), and worst-case query time O(n).
 * Queries are often much faster for well-spread, low-dimensional points.
 * Returned points are copies, so callers cannot mutate the tree through them.
 */
class KDTree(points: List<DoubleArray>) {
    private class Node(
        val point: DoubleArray,
        val axis: Int,
        val left: Node?,
        val right: Node?,
    )

    private val dimension = points.firstOrNull()?.size ?: 0
    private val root: Node?

    init {
        require(points.isEmpty() || dimension > 0) { "Points need at least one coordinate" }
        require(points.all { it.size == dimension && it.all(Double::isFinite) }) {
            "All points must have the same dimension and finite coordinates"
        }
        root = build(points.map(DoubleArray::copyOf), 0)
    }

    private fun build(points: List<DoubleArray>, depth: Int): Node? {
        if (points.isEmpty()) return null
        val axis = depth % dimension
        val sorted = points.sortedBy { it[axis] }
        val middle = sorted.size / 2
        return Node(
            sorted[middle], axis,
            build(sorted.subList(0, middle), depth + 1),
            build(sorted.subList(middle + 1, sorted.size), depth + 1),
        )
    }

    /** Finds the nearest stored point, or null for an empty tree. */
    fun nearestNeighbor(query: DoubleArray): DoubleArray? {
        if (root == null) return null
        require(query.size == dimension && query.all(Double::isFinite)) {
            "Query must have $dimension finite coordinates"
        }

        var bestPoint = root.point
        var bestDistance = squaredDistance(bestPoint, query)

        fun search(node: Node?) {
            if (node == null) return
            val distance = squaredDistance(node.point, query)
            if (distance < bestDistance) {
                bestDistance = distance
                bestPoint = node.point
            }
            val difference = query[node.axis] - node.point[node.axis]
            val near = if (difference < 0) node.left else node.right
            val far = if (difference < 0) node.right else node.left
            search(near)
            // The split distance is a lower bound for every point on the far side.
            if (difference * difference <= bestDistance) search(far)
        }

        search(root)
        return bestPoint.copyOf()
    }
}

@Volatile private var benchmarkChecksum = 0.0

/**
 * Benchmarks construction, 1,000 tree queries, and 1,000 brute-force queries.
 * Both methods use the same seeded random points and queries.
 */
fun runExperiment(k: Int, numPoints: Int): Triple<Duration, Duration, Duration> {
    require(k > 0 && numPoints > 0)
    val random = Random(42 + k * 1_000 + numPoints)
    val points = List(numPoints) { DoubleArray(k) { random.nextDouble() } }
    val queries = List(NUM_QUERIES) { DoubleArray(k) { random.nextDouble() } }

    val buildStart = System.nanoTime()
    val tree = KDTree(points)
    val buildTime = (System.nanoTime() - buildStart).nanoseconds

    var checksum = 0.0
    val treeStart = System.nanoTime()
    for (query in queries) checksum += tree.nearestNeighbor(query)!![0]
    val treeTime = (System.nanoTime() - treeStart).nanoseconds

    val bruteStart = System.nanoTime()
    for (query in queries) checksum += bruteForceNearest(points, query)!![0]
    val bruteTime = (System.nanoTime() - bruteStart).nanoseconds
    benchmarkChecksum = checksum
    return Triple(buildTime, treeTime, bruteTime)
}

fun main() {
    for (k in listOf(2, 5, 10)) runExperiment(k, 100) // Warm up each dimension.
    println("k,points,build_ms,tree_1000_ms,brute_1000_ms")
    for (k in listOf(2, 5, 10)) {
        for (numPoints in listOf(10, 100, 1_000, 10_000)) {
            val trials = List(3) { runExperiment(k, numPoints) }
            val build = trials.map { it.first }.sorted()[1]
            val tree = trials.map { it.second }.sorted()[1]
            val brute = trials.map { it.third }.sorted()[1]
            println("$k,$numPoints,${build.inWholeMicroseconds / 1_000.0}," +
                "${tree.inWholeMicroseconds / 1_000.0},${brute.inWholeMicroseconds / 1_000.0}")
        }
    }
}
