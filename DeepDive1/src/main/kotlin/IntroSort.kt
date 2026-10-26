/**
 * Return a sorted copy. Quick sort handles normal partitions, heap sort bounds
 * the worst case, and insertion sort handles partitions of at most [cutoff].
 */
fun introSort(values: List<Int>, cutoff: Int = 16): List<Int> {
    require(cutoff >= 1) { "cutoff must be positive" }
    val depth = if (values.size < 2) 0 else 2 * (31 - Integer.numberOfLeadingZeros(values.size))
    return introSortWithDepthLimit(values, cutoff, depth)
}

/** Override the depth limit so tests can exercise the heap fallback directly. */
internal fun introSortWithDepthLimit(values: List<Int>, cutoff: Int, depthLimit: Int): List<Int> {
    require(cutoff >= 1) { "cutoff must be positive" }
    require(depthLimit >= 0) { "depth limit cannot be negative" }
    val result = values.toMutableList()
    sortRange(result, 0, result.size, cutoff, depthLimit)
    return result
}

/** Sort the half-open range [start, end), recursing on the smaller side. */
private fun sortRange(a: MutableList<Int>, start: Int, end: Int, cutoff: Int, initialDepth: Int) {
    var low = start
    var high = end
    var depth = initialDepth
    while (high - low > cutoff) {
        if (depth == 0) {
            heapSortRange(a, low, high)
            return
        }
        depth--
        val pivot = medianOfThree(a[low], a[low + (high - low) / 2], a[high - 1])
        var less = low
        var current = low
        var greater = high
        // Three-way partition keeps duplicate values together.
        while (current < greater) {
            when {
                a[current] < pivot -> swap(a, less++, current++)
                a[current] > pivot -> swap(a, current, --greater)
                else -> current++
            }
        }
        if (less - low < high - greater) {
            sortRange(a, low, less, cutoff, depth)
            low = greater
        } else {
            sortRange(a, greater, high, cutoff, depth)
            high = less
        }
    }
    insertionSortRange(a, low, high)
}

private fun medianOfThree(x: Int, y: Int, z: Int): Int = when {
    x < y -> if (y < z) y else if (x < z) z else x
    else -> if (x < z) x else if (y < z) z else y
}

private fun insertionSortRange(a: MutableList<Int>, start: Int, end: Int) {
    for (i in start + 1 until end) {
        val value = a[i]
        var j = i
        while (j > start && a[j - 1] > value) {
            a[j] = a[j - 1]
            j--
        }
        a[j] = value
    }
}

/** Heap indices are relative to start, so fallback sorts only its partition. */
private fun heapSortRange(a: MutableList<Int>, start: Int, end: Int) {
    val size = end - start
    for (parent in size / 2 - 1 downTo 0) siftDown(a, start, parent, size)
    for (last in size - 1 downTo 1) {
        swap(a, start, start + last)
        siftDown(a, start, 0, last)
    }
}

private fun siftDown(a: MutableList<Int>, start: Int, root: Int, size: Int) {
    var parent = root
    while (2 * parent + 1 < size) {
        val left = 2 * parent + 1
        val right = left + 1
        val larger = if (right < size && a[start + right] > a[start + left]) right else left
        if (a[start + parent] >= a[start + larger]) return
        swap(a, start + parent, start + larger)
        parent = larger
    }
}

private fun swap(a: MutableList<Int>, i: Int, j: Int) {
    val temporary = a[i]
    a[i] = a[j]
    a[j] = temporary
}
