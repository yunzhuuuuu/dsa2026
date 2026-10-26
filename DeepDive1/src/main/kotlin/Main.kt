fun main(args: Array<String>) {
    if (args.contains("benchmark")) runBenchmarks()
    else {
        println(introSort(listOf(8, 3, 6, 3, 1, 9)))
        println("Run with 'benchmark' to compare algorithms and cutoff values.")
    }
}
