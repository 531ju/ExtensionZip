package com.kjj.extension.value

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SpanWhileTest {
    @Test
    fun separatesAtFirstFailureAndStopsCallingPredicate() {
        val calls = mutableListOf<Int>()
        val result = listOf(1, 2, 0, 3).spanWhile { calls.add(it); it > 0 }
        assertEquals(listOf(1, 2) to listOf(0, 3), result)
        assertEquals(listOf(1, 2, 0), calls)
    }

    @Test
    fun handlesEmptyAllMatchingFirstFailureAndNulls() {
        assertEquals(emptyList<Int>() to emptyList<Int>(), emptyList<Int>().spanWhile { error("called") })
        assertEquals(listOf(1, 2) to emptyList<Int>(), listOf(1, 2).spanWhile { it > 0 })
        assertEquals(emptyList<Int>() to listOf(0, 1), listOf(0, 1).spanWhile { it > 0 })
        assertEquals(listOf(1) to listOf(null, 2), listOf(1, null, 2).spanWhile { it != null })
    }

    @Test
    fun consumesSingleUseIterableOnce() {
        val iterator = listOf(1, 2, 0, 4).iterator()
        var iteratorCalls = 0
        val input = Iterable { check(++iteratorCalls == 1); iterator }
        assertEquals(listOf(1, 2) to listOf(0, 4), input.spanWhile { it > 0 })
        assertEquals(1, iteratorCalls)
    }

    @Test
    fun propagatesPredicateException() {
        val failure = IllegalStateException("failure")
        val actual = assertThrows(IllegalStateException::class.java) {
            listOf(1, 2).spanWhile { if (it == 2) throw failure else true }
        }
        assertEquals(failure, actual)
    }
}
