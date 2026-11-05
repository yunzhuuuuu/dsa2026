# Assignment 7: Associative Arrays and LZ78

## Implementation

`ChainedHashTable<K, V>` implements the assignment's associative array interface. It uses separate chaining, `floorMod(hashCode, prime capacity)` to choose a bucket, and rehashes into a larger prime-sized table before the load factor exceeds 0.75. Inserting an existing key replaces its value without changing the size.

`LZ78Encoder` uses this table to map previously seen phrases to indices. It reads UTF-8 bytes, starting with the empty phrase at index 0. When a phrase is new, it emits a flag bit `0`, the index of the known prefix, and the next byte as eight bits. The index width grows with the dictionary. If input ends on an already-known phrase, it emits a flag bit `1` and that phrase's index. The result is a `String` of `0` and `1` characters representing the encoded bitstream. A decoder is outside the scope of this submission.

The encoded string is meant to represent bits. Storing the characters `0` and `1` directly as a UTF-8 text file would take one byte per bit; a production compressor would pack those bits into bytes and record the bit length or padding. The measurements below compare the logical bitstream length with the original UTF-8 bit length.

## Results

Run `MainKt` with no arguments to reproduce these four samples. It also accepts file paths as arguments and measures their contents.

| Input | Original bits | Encoded bits | Encoded/original | Result |
|---|---:|---:|---:|---|
| `ABABBA` | 48 | 42 | 0.875 | 12.5% smaller |
| `ABCDEFGHIJKLMNOPQRSTUVWXYZ` | 208 | 334 | 1.606 | 60.6% larger |
| `ABABBA` repeated 200 times | 9,600 | 1,658 | 0.173 | 82.7% smaller |
| `The quick brown fox jumps over the lazy dog. ` repeated 40 times | 14,400 | 5,998 | 0.417 | 58.3% smaller |

Repeated phrases make later dictionary references cheaper than writing all the original bytes again. Distinct letters have no recurring phrases, so each one costs a flag, an index, and its literal byte; that input expands. These results are specific to these samples and this bit format. They exclude any header, byte padding, or file format metadata that packed storage would need.

## Tests

`src/test/kotlin` covers insertion, replacement, removal, collisions, negative hash codes, rehashing, nullable values, exact LZ78 output for small strings, final known phrases, empty input, and UTF-8 input. Run with `mvn test` in this directory when Maven is available.
