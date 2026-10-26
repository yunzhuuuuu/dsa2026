import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IntroSortTest {
    @Test
    fun sortsEdgeCasesAndPatterns() {
        val cases = listOf(
            emptyList(), listOf(5), listOf(2, 1),
            listOf(Int.MAX_VALUE, -1, Int.MIN_VALUE, 0, Int.MAX_VALUE),
            (0 until 1_000).toList(),
            (1_000 downTo 1).toList(),
            List(1_000) { it % 5 },
            List(1_000) { 7 },
            List(1_000) { Random(42 + it).nextInt() },
        )
        for (cutoff in listOf(1, 8, 16, 32, 64)) {
            for (input in cases) {
                val original = input.toList()
                assertEquals(input.sorted(), introSort(input, cutoff), "cutoff=$cutoff, size=${input.size}")
                assertEquals(original, input, "input was modified")
            }
        }
    }

    @Test
    fun heapFallbackSortsItsPartition() {
        val input = listOf(9, 4, 7, 1, 8, 2, 6, 3, 5, 0)
        assertEquals(input.sorted(), introSortWithDepthLimit(input, cutoff = 2, depthLimit = 0))
        assertEquals(input.sorted(), introSortWithDepthLimit(input, cutoff = 2, depthLimit = 1))
    }

    @Test
    fun rejectsInvalidParameters() {
        assertFailsWith<IllegalArgumentException> { introSort(listOf(2, 1), 0) }
        assertFailsWith<IllegalArgumentException> { introSortWithDepthLimit(listOf(2, 1), 1, -1) }
    }

    @Test
    fun matchesReferenceOnManySmallInputs() {
        val random = Random(20261025)
        repeat(300) {
            val input = List(random.nextInt(0, 150)) { random.nextInt(-20, 21) }
            assertEquals(input.sorted(), introSort(input, cutoff = 8))
        }
    }
}
