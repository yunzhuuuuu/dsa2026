/**
 * Encodes UTF-8 bytes with LZ78, using [ChainedHashTable] as the phrase dictionary.
 * The result is a string of binary digits (one character per bit).
 *
 * Each new phrase emits a 0 bit, a dictionary index, and an 8-bit literal.
 * If the input ends on an existing phrase, it emits a 1 bit and its index.
 * An index uses the minimum number of bits needed for the current dictionary,
 * with at least one bit. The dictionary starts with entry 0 = empty phrase.
 */
class LZ78Encoder {
    /** Returns the encoded bitstream for [input], or an empty string for empty input. */
    fun encode(input: String): String {
        val dictionary: AssociativeArray<String, Int> = ChainedHashTable()
        dictionary[""] = 0
        var nextIndex = 1
        val bits = StringBuilder()
        val phrase = StringBuilder()

        for (byte in input.toByteArray(Charsets.UTF_8)) {
            val symbol = (byte.toInt() and 0xff).toChar()
            phrase.append(symbol)
            val current = phrase.toString()
            if (current in dictionary) continue

            val prefix = current.dropLast(1)
            bits.append('0')
            appendBits(bits, dictionary[prefix]!!, indexWidth(nextIndex))
            appendBits(bits, symbol.code, 8)
            dictionary[current] = nextIndex++
            phrase.setLength(0)
        }

        if (phrase.isNotEmpty()) {
            bits.append('1')
            appendBits(bits, dictionary[phrase.toString()]!!, indexWidth(nextIndex))
        }
        return bits.toString()
    }

    private fun indexWidth(nextIndex: Int): Int =
        maxOf(1, Int.SIZE_BITS - Integer.numberOfLeadingZeros(nextIndex - 1))

    private fun appendBits(output: StringBuilder, value: Int, width: Int) {
        for (shift in width - 1 downTo 0) {
            output.append(if ((value ushr shift) and 1 == 1) '1' else '0')
        }
    }
}
