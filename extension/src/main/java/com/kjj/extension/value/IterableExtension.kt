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

/**
 * 각 원소를 변환하여 null이 아닌 결과와 변환에 실패한 원본을 분리합니다.
 * 유한한 입력을 한 번 순회하며 [transform]을 원소마다 한 번 호출합니다.
 * 두 목록은 각각 입력 순서를 유지하고, null 결과는 실패로 취급합니다.
 * 변환 예외는 그대로 전달되며 부분 결과는 반환하지 않습니다.
 *
 * @return 성공한 변환 결과와 실패한 원본을 순서대로 담은 쌍
 */
fun <T, R : Any> Iterable<T>.mapNotNullPartitioned(transform: (T) -> R?): Pair<List<R>, List<T>> {
    val mapped = ArrayList<R>()
    val rejected = ArrayList<T>()
    for (element in this) {
        val result = transform(element)
        if (result == null) rejected.add(element) else mapped.add(result)
    }
    return mapped to rejected
}

/**
 * 조건을 만족하는 연속된 앞부분과 첫 불일치 원소부터의 나머지를 분리합니다.
 * 유한한 입력을 한 번 순회하고 [predicate]는 첫 불일치 원소까지만 호출합니다.
 * 두 목록은 입력 순서를 보존하며 입력과 원소를 변경하지 않습니다.
 *
 * @return 조건을 만족하는 앞부분과 나머지 목록의 쌍
 */
fun <T> Iterable<T>.spanWhile(predicate: (T) -> Boolean): Pair<List<T>, List<T>> {
    val prefix = ArrayList<T>()
    val remainder = ArrayList<T>()
    var inPrefix = true
    for (element in this) {
        if (inPrefix && predicate(element)) {
            prefix.add(element)
        } else {
            inPrefix = false
            remainder.add(element)
        }
    }
    return prefix to remainder
}

/**
 * 두 유한한 입력의 원소를 수신 객체부터 번갈아 나열합니다.
 * 한쪽이 끝나면 다른 쪽의 남은 원소를 순서대로 덧붙입니다.
 * 각 입력을 한 번 순회하며 null과 중복 원소를 보존합니다.
 * 반복자 예외는 그대로 전달하며 부분 결과는 반환하지 않습니다.
 *
 * @return 두 입력을 교차한 새 읽기 전용 목록
 */
fun <T> Iterable<T>.interleave(other: Iterable<T>): List<T> {
    val left = iterator()
    val right = other.iterator()
    val result = ArrayList<T>()
    while (left.hasNext() && right.hasNext()) {
        result.add(left.next())
        result.add(right.next())
    }
    while (left.hasNext()) result.add(left.next())
    while (right.hasNext()) result.add(right.next())
    return result
}
