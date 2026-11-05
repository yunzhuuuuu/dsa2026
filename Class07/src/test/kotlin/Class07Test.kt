import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ChainedHashTableTest {
    private data class CollidingKey(val id: Int) {
        override fun hashCode(): Int = Int.MIN_VALUE
    }

    @Test
    fun insertReplaceAndRemove() {
        val table = ChainedHashTable<String, Int>()
        assertFalse("a" in table)
        assertEquals(null, table["a"])
        assertFalse(table.remove("a"))

        table["a"] = 1
        table["b"] = 2
        table["a"] = 3
        assertEquals(2, table.size())
        assertEquals(3, table["a"])
        assertEquals(setOf("a" to 3, "b" to 2), table.keyValuePairs().toSet())

        assertTrue(table.remove("a"))
        assertFalse("a" in table)
        assertEquals(1, table.size())
        assertEquals(2, table["b"])
    }

    @Test
    fun collisionsAndRehashingKeepEveryEntry() {
        val table = ChainedHashTable<CollidingKey, String>(2)
        for (i in 0 until 100) table[CollidingKey(i)] = "value-$i"
        assertEquals(100, table.size())
        for (i in 0 until 100) assertEquals("value-$i", table[CollidingKey(i)])

        for (i in 0 until 50) assertTrue(table.remove(CollidingKey(i)))
        assertEquals(50, table.size())
        for (i in 50 until 100) assertEquals("value-$i", table[CollidingKey(i)])
    }

    @Test
    fun nullableValuesStillHaveKeys() {
        val table = ChainedHashTable<String, Int?>()
        table["present"] = null
        assertTrue("present" in table)
        assertEquals(1, table.size())
    }
}

class LZ78EncoderTest {
    private val encoder = LZ78Encoder()

    @Test
    fun emptyInputProducesEmptyOutput() {
        assertEquals("", encoder.encode(""))
    }

    @Test
    fun aabUsesPreviousAAsPrefix() {
        // A = (0, A), AB = (1, B).
        assertEquals("00010000010101000010", encoder.encode("AAB"))
    }

    @Test
    fun finalKnownPhraseIsEmitted() {
        // A followed by a final A: 0 + index 0 + A, then 1 + index 1.
        assertEquals("000100000111", encoder.encode("AA"))
    }

    @Test
    fun indexWidthGrowsAndUsesTheLongestKnownPrefix() {
        // A | B | AB | BA; the last two references need two index bits.
        val expected = "0001000001" + "0001000010" + "00101000010" + "01001000001"
        assertEquals(expected, encoder.encode("ABABBA"))
    }

    @Test
    fun utf8InputIsProcessedAsBytes() {
        val result = encoder.encode("é")
        assertEquals(20, result.length) // C3 and A9 are separate UTF-8 bytes.
        assertTrue(result.all { it == '0' || it == '1' })
    }
}
