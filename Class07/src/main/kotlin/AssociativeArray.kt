/** A mapping from keys of type [K] to values of type [V]. */
interface AssociativeArray<K, V> {
    /** Inserts or replaces the value associated with [k]. */
    operator fun set(k: K, v: V)

    /** Returns whether [k] has a mapping. */
    operator fun contains(k: K): Boolean

    /** Returns the value associated with [k], or null when it is absent. */
    operator fun get(k: K): V?

    /** Removes [k] and returns whether it was present. */
    fun remove(k: K): Boolean

    /** Returns the number of distinct keys. */
    fun size(): Int

    /** Returns a snapshot of every key and value pair. */
    fun keyValuePairs(): List<Pair<K, V>>
}

/**
 * A hash table using separate chaining. The bucket index is the key's hash
 * divided modulo a prime capacity. Capacity grows before load exceeds 0.75.
 */
class ChainedHashTable<K, V>(initialCapacity: Int = 11) : AssociativeArray<K, V> {
    private var buckets: Array<MutableList<Pair<K, V>>> = makeBuckets(nextPrime(initialCapacity))
    private var count = 0

    override operator fun set(k: K, v: V) {
        val chain = buckets[bucketIndex(k, buckets.size)]
        val existing = chain.indexOfFirst { it.first == k }
        if (existing >= 0) {
            chain[existing] = k to v
            return
        }

        if ((count + 1) * 4 > buckets.size * 3) {
            rehash(nextPrime(buckets.size * 2))
        }
        buckets[bucketIndex(k, buckets.size)].add(k to v)
        count++
    }

    override operator fun contains(k: K): Boolean =
        buckets[bucketIndex(k, buckets.size)].any { it.first == k }

    override operator fun get(k: K): V? =
        buckets[bucketIndex(k, buckets.size)].firstOrNull { it.first == k }?.second

    override fun remove(k: K): Boolean {
        val chain = buckets[bucketIndex(k, buckets.size)]
        val index = chain.indexOfFirst { it.first == k }
        if (index < 0) return false
        chain.removeAt(index)
        count--
        return true
    }

    override fun size(): Int = count

    override fun keyValuePairs(): List<Pair<K, V>> = buckets.flatMap { it.toList() }

    private fun rehash(newCapacity: Int) {
        val oldPairs = keyValuePairs()
        buckets = makeBuckets(newCapacity)
        for ((key, value) in oldPairs) {
            buckets[bucketIndex(key, newCapacity)].add(key to value)
        }
    }

    private fun bucketIndex(key: K, capacity: Int): Int =
        Math.floorMod(key?.hashCode() ?: 0, capacity)

    private fun makeBuckets(capacity: Int): Array<MutableList<Pair<K, V>>> =
        Array(capacity) { mutableListOf() }

    private fun nextPrime(atLeast: Int): Int {
        require(atLeast > 0) { "Capacity must be positive" }
        var candidate = maxOf(2, atLeast)
        while (!isPrime(candidate)) candidate++
        return candidate
    }

    private fun isPrime(value: Int): Boolean {
        if (value < 2) return false
        var divisor = 2
        while (divisor <= value / divisor) {
            if (value % divisor == 0) return false
            divisor++
        }
        return true
    }
}
