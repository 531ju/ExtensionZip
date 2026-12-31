package com.kjj.extension.value

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test

class MapNotNullPartitionedTest {
    @Test
    fun separatesParsedValuesAndRejectedInputsInOrder() {
        val (numbers, rejected) = listOf("2", "bad", "1", "bad", "").mapNotNullPartitioned { it.toIntOrNull() }
        assertEquals(listOf(2, 1), numbers)
        assertEquals(listOf("bad", "bad", ""), rejected)
    }

    @Test
    fun handlesEmptyAndNullableInputs() {
        var calls = 0
        val empty = emptyList<String>().mapNotNullPartitioned { calls++; it.toIntOrNull() }
        assertEquals(emptyList<Int>(), empty.first)
        assertEquals(emptyList<String>(), empty.second)
        assertEquals(0, calls)
        val result = listOf(null, "7", null).mapNotNullPartitioned { it?.toIntOrNull() }
        assertEquals(listOf(7), result.first)
        assertEquals(listOf(null, null), result.second)
    }

    @Test
    fun traversesOnceAndCallsTransformOncePerElement() {
        var iterations = 0
        val input = Iterable { check(++iterations == 1); listOf("1", "x", "3").iterator() }
        val visited = mutableListOf<String>()
        val result = input.mapNotNullPartitioned { visited.add(it); it.toIntOrNull() }
        assertEquals(listOf("1", "x", "3"), visited)
        assertEquals(listOf(1, 3) to listOf("x"), result)
    }

    @Test
    fun propagatesExceptionAndStopsTraversal() {
        val failure = IllegalStateException("failure")
        val visited = mutableListOf<Int>()
        try {
            listOf(1, 2, 3).mapNotNullPartitioned {
                visited.add(it)
                if (it == 2) throw failure
                it
            }
            fail("Expected exception")
        } catch (actual: IllegalStateException) {
            assertSame(failure, actual)
        }
        assertEquals(listOf(1, 2), visited)
    }
}
