/** Prints encoded sizes for built-in examples or for files supplied as arguments. */
fun main(args: Array<String>) {
    val inputs = if (args.isEmpty()) {
        listOf(
            "Short example" to "ABABBA",
            "Distinct letters" to "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            "Repeated text" to "ABABBA".repeat(200),
            "English sentence" to "The quick brown fox jumps over the lazy dog. ".repeat(40),
        )
    } else {
        args.map { path -> path to java.io.File(path).readText() }
    }

    val encoder = LZ78Encoder()
    for ((name, input) in inputs) {
        val originalBits = input.toByteArray(Charsets.UTF_8).size * 8
        val compressedBits = encoder.encode(input).length
        val ratio = if (originalBits == 0) 0.0 else compressedBits.toDouble() / originalBits
        println("$name: original=$originalBits bits, encoded=$compressedBits bits, ratio=%.3f".format(ratio))
    }
}
