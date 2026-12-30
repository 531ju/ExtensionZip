package com.kjj.extension.value

/**
 * Returns a new list with the element at [fromIndex] moved to [toIndex].
 * Both indices refer to positions in the original list; [toIndex] is the final position.
 * The receiver is not modified, including when both indices are equal.
 * @throws IndexOutOfBoundsException if either index is outside [List.indices].
 */
fun <T> List<T>.moved(fromIndex: Int, toIndex: Int): List<T> {
    if (fromIndex !in indices || toIndex !in indices) {
        throw IndexOutOfBoundsException("fromIndex=$fromIndex, toIndex=$toIndex, size=$size")
    }
    return toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
}

/**
 * [predicate]를 만족하는 첫 항목만 [transform]으로 바꾼 목록을 반환합니다.
 * 일치하는 항목이 없으면 [transform]을 호출하지 않고 원본 목록을 그대로 반환합니다.
 * 목록은 얕게 복사하므로 원본 상태를 유지하려면 항목을 직접 수정하지 말고 새 값을 반환하세요.
 */
fun <T> List<T>.updatedFirst(predicate: (T) -> Boolean, transform: (T) -> T): List<T> {
    val index = indexOfFirst(predicate)
    if (index == -1) return this
    return toMutableList().apply { this[index] = transform(this[index]) }
}
