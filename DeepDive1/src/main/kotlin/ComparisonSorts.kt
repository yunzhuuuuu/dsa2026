/** Copies of my Class04 sorting algorithms, used as comparison baselines. */
fun heapSort(values: List<Int>): List<Int> {
    val result = values.toMutableList()
    for (parent in result.size / 2 - 1 downTo 0) comparisonSiftDown(result, parent, result.size)
    for (end in result.lastIndex downTo 1) {
        val temporary = result[0]
        result[0] = result[end]
        result[end] = temporary
        comparisonSiftDown(result, 0, end)
    }
    return result
}

private fun comparisonSiftDown(heap: MutableList<Int>, start: Int, size: Int) {
    var parent = start
    while (true) {
        val left = parent * 2 + 1
        if (left >= size) return
        val right = left + 1
        val larger = if (right < size && heap[right] > heap[left]) right else left
        if (heap[parent] >= heap[larger]) return
        val temporary = heap[parent]
        heap[parent] = heap[larger]
        heap[larger] = temporary
        parent = larger
    }
}

fun mergeSort(values: List<Int>): List<Int> {
    if (values.size <= 1) return values.toList()
    val middle = values.size / 2
    val left = mergeSort(values.subList(0, middle))
    val right = mergeSort(values.subList(middle, values.size))
    val result = ArrayList<Int>(values.size)
    var i = 0
    var j = 0
    while (i < left.size && j < right.size) {
        if (left[i] <= right[j]) result.add(left[i++]) else result.add(right[j++])
    }
    while (i < left.size) result.add(left[i++])
    while (j < right.size) result.add(right[j++])
    return result
}

fun quickSort(values: List<Int>): List<Int> {
    val result = values.toMutableList()
    quickSortRange(result, 0, result.lastIndex)
    return result
}

private fun quickSortRange(values: MutableList<Int>, low: Int, high: Int) {
    if (low >= high) return
    val pivot = values[(low + high) / 2]
    var left = low
    var right = high
    while (left <= right) {
        while (values[left] < pivot) left++
        while (values[right] > pivot) right--
        if (left <= right) {
            val temporary = values[left]
            values[left] = values[right]
            values[right] = temporary
            left++
            right--
        }
    }
    if (low < right) quickSortRange(values, low, right)
    if (left < high) quickSortRange(values, left, high)
}
