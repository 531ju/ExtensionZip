package com.kjj.extension.value

/**
 * Pairs finite inputs in iteration order, preserving null elements.
 * Traverses each input once and throws [IllegalArgumentException] if their lengths differ.
 * Checks both iterators before reading a pair; never reads the longer input's unpaired elements.
 * The mismatch message does not include input values.
 */
fun <T, R> Iterable<T>.zipExact(other: Iterable<R>): List<Pair<T, R>> {
    val left = iterator()
    val right = other.iterator()
    val result = ArrayList<Pair<T, R>>()
    while (true) {
        val hasLeft = left.hasNext()
        val hasRight = right.hasNext()
        require(hasLeft == hasRight) { "Iterable lengths differ." }
        if (!hasLeft) return result
        result.add(left.next() to right.next())
    }
}

/** Returns repeated keys once, in the order in which their second occurrence is encountered. */
fun <T, K> Iterable<T>.duplicateKeysBy(selector: (T) -> K): Set<K> {
    val seen = HashSet<K>()
    val duplicates = LinkedHashSet<K>()
    for (element in this) {
        val key = selector(element)
        if (!seen.add(key)) duplicates.add(key)
    }
    return duplicates
}

/**
 * Returns a map in input order, throwing [IllegalArgumentException] at the first duplicate key.
 * Supports null keys and values; calls [keySelector] once per visited element in a single traversal.
 * Unlike [duplicateKeysBy], stops immediately instead of collecting all duplicate keys.
 */
fun <T, K> Iterable<T>.associateByUnique(keySelector: (T) -> K): Map<K, T> {
    val result = LinkedHashMap<K, T>()
    for (element in this) {
        val key = keySelector(element)
        require(!result.containsKey(key)) { "Duplicate key encountered." }
        result[key] = element
    }
    return result
}
