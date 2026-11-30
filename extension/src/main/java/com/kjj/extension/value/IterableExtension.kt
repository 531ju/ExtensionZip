package com.kjj.extension.value

/**
 * 연속한 원소의 키가 구조적으로 같은(`==`) 동안 하나의 그룹으로 묶습니다.
 * 입력 순서와 null 원소·키를 보존하며 빈 입력에는 빈 리스트를 반환합니다.
 * 유한한 입력을 한 번 순회하고 [keySelector]를 원소마다 정확히 한 번 호출합니다.
 */
fun <T, K> Iterable<T>.chunkedBy(keySelector: (T) -> K): List<List<T>> {
    val iterator = iterator()
    if (!iterator.hasNext()) return emptyList()

    val first = iterator.next()
    var previousKey = keySelector(first)
    var chunk = arrayListOf(first)
    val result = ArrayList<List<T>>()
    result.add(chunk)

    while (iterator.hasNext()) {
        val element = iterator.next()
        val key = keySelector(element)
        if (previousKey != key) {
            chunk = ArrayList()
            result.add(chunk)
        }
        chunk.add(element)
        previousKey = key
    }
    return result
}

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
