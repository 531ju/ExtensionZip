package com.kjj.extension.value

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class ChunkedByTest {
    @Test fun emptyInputDoesNotCallSelector() {
        val input = SinglePassIterable(emptyList<Int>())
        assertEquals(emptyList<List<Int>>(), input.chunkedBy { error("No elements") })
        assertConsumed(input, 0)
    }

    @Test fun singletonCallsSelectorOnce() {
        var calls = 0
        assertEquals(listOf(listOf(7)), listOf(7).chunkedBy { calls++; it })
        assertEquals(1, calls)
    }

    @Test fun equalKeysFormOneChunk() {
        assertEquals(listOf(listOf(1, 3, 5)), listOf(1, 3, 5).chunkedBy { it % 2 })
    }

    @Test fun distinctKeysFormSingletonChunks() {
        assertEquals(listOf(listOf(3), listOf(1), listOf(2)), listOf(3, 1, 2).chunkedBy { it })
    }

    @Test fun onlyConsecutiveEqualKeysAreGrouped() {
        assertEquals(
            listOf(listOf("A", "A"), listOf("B"), listOf("A")),
            listOf("A", "A", "B", "A").chunkedBy { it }
        )
    }

    @Test fun alternatingKeysStaySeparate() {
        val values = listOf(1, 2, 1, 2)
        assertEquals(values.map { listOf(it) }, values.chunkedBy { it })
    }

    @Test fun comparesKeysStructurallyWithoutHashing() {
        val values = listOf(1, 1, 2, 1)
        assertEquals(
            listOf(listOf(1, 1), listOf(2), listOf(1)),
            values.chunkedBy { StructuralKey(it) }
        )
    }

    @Test fun nullableKeysCanStartEndAndRepeatAcrossBoundaries() {
        assertEquals(
            listOf(listOf(1, 3), listOf(2, 4), listOf(5)),
            listOf(1, 3, 2, 4, 5).chunkedBy { if (it % 2 == 1) null else "even" }
        )
    }

    @Test fun preservesNullElementsAndNullableIdentityKeys() {
        val values = listOf(null, null, "A", "A", null, "B", null)
        assertEquals(
            listOf(listOf(null, null), listOf("A", "A"), listOf(null), listOf("B"), listOf(null)),
            values.chunkedBy { it }
        )
        assertEquals(listOf(listOf(null)), listOf<String?>(null).chunkedBy { it })
    }

    @Test fun allNullKeysFormOneChunkIncludingNullElements() {
        val values = listOf(null, "A", null)
        assertEquals(listOf(values), values.chunkedBy { null })
    }

    @Test fun traversesOnceAndSelectsEachElementOnceInInputOrder() {
        val values = listOf(3, 1, 2, 4, 1)
        val input = SinglePassIterable(values)
        val selected = mutableListOf<Int>()
        val result = input.chunkedBy { selected.add(it); it % 2 }
        assertEquals(listOf(listOf(3, 1), listOf(2, 4), listOf(1)), result)
        assertEquals(values, selected)
        assertConsumed(input, values.size)
    }

    @Test fun preservesReferencesWithoutModifyingOrAliasingInputList() {
        val first = Any()
        val second = Any()
        val input = mutableListOf(first, second)
        val result = input.chunkedBy { 0 }
        assertEquals(listOf(first, second), input)
        assertSame(first, result.single()[0])
        assertSame(second, result.single()[1])
        input.clear()
        assertEquals(listOf(listOf(first, second)), result)
    }

    @Test fun selectorExceptionPropagatesWithoutReadingRemainingElements() {
        val input = SinglePassIterable(listOf(1, 2, 3))
        val failure = IllegalStateException("selector failure")
        val selected = mutableListOf<Int>()
        val actual = assertThrows(IllegalStateException::class.java) {
            input.chunkedBy { selected.add(it); if (it == 2) throw failure else it }
        }
        assertSame(failure, actual)
        assertEquals(listOf(1, 2), selected)
        assertConsumed(input, 2)
    }

    private class StructuralKey(private val value: Int) {
        override fun equals(other: Any?): Boolean = other is StructuralKey && value == other.value
        override fun hashCode(): Int = error("Keys must not be hashed")
    }

    private fun assertConsumed(input: SinglePassIterable<*>, count: Int) {
        assertEquals(1, input.iteratorCalls)
        assertEquals(count, input.nextCalls)
    }

    private class SinglePassIterable<T>(private val values: List<T>) : Iterable<T> {
        var iteratorCalls = 0
            private set
        var nextCalls = 0
            private set

        override fun iterator(): Iterator<T> {
            check(++iteratorCalls == 1) { "Input must only be traversed once" }
            return object : Iterator<T> {
                override fun hasNext(): Boolean = nextCalls < values.size
                override fun next(): T = values[nextCalls++]
            }
        }
    }
}
