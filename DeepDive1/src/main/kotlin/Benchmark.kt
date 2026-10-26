import java.io.File
import kotlin.random.Random
import kotlin.system.measureNanoTime

private data class Algorithm(val name: String, val sort: (List<Int>) -> List<Int>)

/** Measure sorting performance and save the results used by the report. */
fun runBenchmarks() {
    val algorithms = listOf(
        Algorithm("Introsort", ::introSort),
        Algorithm("Quick sort", ::quickSort),
        Algorithm("Heap sort", ::heapSort),
        Algorithm("Merge sort", ::mergeSort),
    )
    val sizes = listOf(1_000, 10_000, 100_000, 500_000)
    val comparisonSizes = listOf(1_000, 10_000, 50_000, 100_000, 500_000)
    val patternNames = listOf("Random", "Sorted", "Reverse sorted", "Duplicate-heavy")
    val trials = 7
    val warmup = List(2_000) { Random(20261025 + it).nextInt() }
    repeat(3) { algorithms.forEach { it.sort(warmup) } }

    val comparisonRows = mutableListOf<ComparisonResult>()
    val cutoffRows = mutableListOf<CutoffResult>()
    for (size in comparisonSizes) {
        val random = Random(20261025 + size)
        val patterns = linkedMapOf(
            "Random" to List(size) { random.nextInt() },
            "Sorted" to (0 until size).toList(),
            "Reverse sorted" to (size downTo 1).toList(),
            "Duplicate-heavy" to List(size) { random.nextInt(8) },
        )
        for ((pattern, input) in patterns) {
            val expected = input.sorted()
            for (algorithm in algorithms) {
                val time = medianMillis(trials, input, expected, algorithm.sort)
                comparisonRows.add(ComparisonResult(size, pattern, algorithm.name, time))
            }
            if (size in sizes) {
                for (cutoff in listOf(8, 16, 32, 64)) {
                    repeat(3) { introSort(warmup, cutoff) }
                    val time = medianMillis(trials, input, expected) { introSort(it, cutoff) }
                    cutoffRows.add(CutoffResult(size, pattern, cutoff, time))
                }
            }
        }
    }

    File("assets").mkdirs()
    File("assets/benchmark_results.csv").printWriter().use { out ->
        out.println("size,pattern,algorithm,median_ms")
        comparisonRows.forEach { out.println("${it.size},${it.pattern},${it.algorithm},${number(it.timeMs)}") }
    }
    File("assets/cutoff_results.csv").printWriter().use { out ->
        out.println("size,pattern,cutoff,median_ms")
        cutoffRows.forEach { out.println("${it.size},${it.pattern},${it.cutoff},${number(it.timeMs)}") }
    }

    println("Algorithms on random input by size (ms; median of $trials trials):")
    println("| Input size | ${algorithms.joinToString(" | ") { it.name }} |")
    println("|---:|${algorithms.joinToString("|") { "---:" }}|")
    for (size in sizes) {
        val cells = algorithms.map { algorithm -> comparisonRows.single {
            it.size == size && it.pattern == "Random" && it.algorithm == algorithm.name
        }.timeMs }
        println("| $size | ${cells.joinToString(" | ") { number(it) }} |")
    }
    println("\nAlgorithms by pattern at 50,000 elements (ms; median of $trials trials):")
    println("| Input pattern | ${algorithms.joinToString(" | ") { it.name }} |")
    println("|---|${algorithms.joinToString("|") { "---:" }}|")
    for (pattern in patternNames) {
        val cells = algorithms.map { algorithm -> comparisonRows.single {
            it.size == 50_000 && it.pattern == pattern && it.algorithm == algorithm.name
        }.timeMs }
        println("| $pattern | ${cells.joinToString(" | ") { number(it) }} |")
    }
    println("\nIntrosort by pattern and cutoff, averaged across four input sizes (ms):")
    val cutoffs = listOf(8, 16, 32, 64)
    println("| Input pattern | ${cutoffs.joinToString(" | ") { "Cutoff $it" }} |")
    println("|---|${cutoffs.joinToString("|") { "---:" }}|")
    for (pattern in patternNames) {
        val cells = cutoffs.map { cutoff ->
            cutoffRows.filter { it.pattern == pattern && it.cutoff == cutoff }
                .map { it.timeMs }.average()
        }
        println("| $pattern | ${cells.joinToString(" | ") { number(it) }} |")
    }
    println("Saved assets/benchmark_results.csv and assets/cutoff_results.csv")
}

private data class ComparisonResult(val size: Int, val pattern: String, val algorithm: String, val timeMs: Double)
private data class CutoffResult(val size: Int, val pattern: String, val cutoff: Int, val timeMs: Double)

private fun number(value: Double): String = "%.3f".format(java.util.Locale.US, value)

private fun medianMillis(trials: Int, input: List<Int>, expected: List<Int>, sort: (List<Int>) -> List<Int>): Double {
    val times = List(trials) {
        lateinit var result: List<Int>
        val elapsed = measureNanoTime { result = sort(input) }
        check(result == expected) { "A benchmark algorithm returned an incorrect result" }
        elapsed / 1_000_000.0
    }.sorted()
    return times[trials / 2]
}
