package com.kjj.extension.value

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class ZipExactTest {
    @Test fun returnsEmptyListForTwoEmptyInputs() {
        val left = SinglePassIterable(emptyList<Int>())
        val right = SinglePassIterable(emptyList<String>())
        assertEquals(emptyList<Pair<Int, String>>(), left.zipExact(right))
        assertConsumed(left, 0)
        assertConsumed(right, 0)
    }

    @Test fun preservesOrderAndTraversesEachInputOnce() {
        val left = SinglePassIterable(listOf(3, 1, 3))
        val right = SinglePassIterable(listOf("c", "a", "b"))
        assertEquals(listOf(3 to "c", 1 to "a", 3 to "b"), left.zipExact(right))
        assertConsumed(left, 3)
        assertConsumed(right, 3)
    }

    @Test fun preservesNullsOnEitherSide() {
        assertEquals(
            listOf(null to "a", 2 to null, null to null),
            listOf<Int?>(null, 2, null).zipExact(listOf<String?>("a", null, null))
        )
    }

    @Test fun preservesElementIdentityAndDoesNotModifyInputs() {
        val value = Any()
        val left = mutableListOf(value)
        val right = mutableListOf(value)
        val result = left.zipExact(right)
        assertSame(value, result.single().first)
        assertSame(value, result.single().second)
        assertEquals(listOf(value), left)
        assertEquals(listOf(value), right)
    }

    @Test fun rejectsLongerLeftWithoutReadingUnpairedElements() {
        assertMismatch(leftSize = 3, rightSize = 1)
    }

    @Test fun rejectsLongerRightWithoutReadingUnpairedElements() {
        assertMismatch(leftSize = 1, rightSize = 3)
    }

    @Test fun rejectsEmptyLeftWithoutReadingRight() {
        assertMismatch(leftSize = 0, rightSize = 2)
    }

    @Test fun rejectsEmptyRightWithoutReadingLeft() {
        assertMismatch(leftSize = 2, rightSize = 0)
    }

    private fun assertMismatch(leftSize: Int, rightSize: Int) {
        val secret = object {
            override fun toString(): String = error("Input values must not be exposed")
        }
        val pairedCount = minOf(leftSize, rightSize)
        val left = SinglePassIterable(List(leftSize) { secret }, pairedCount)
        val right = SinglePassIterable(List(rightSize) { secret }, pairedCount)
        val exception = assertThrows(IllegalArgumentException::class.java) {
            left.zipExact(right)
        }
        assertEquals("Iterable lengths differ.", exception.message)
        assertConsumed(left, pairedCount)
        assertConsumed(right, pairedCount)
    }

    private fun assertConsumed(input: SinglePassIterable<*>, count: Int) {
        assertEquals(1, input.iteratorCalls)
        assertEquals(count, input.nextCalls)
    }

    private class SinglePassIterable<T>(
        private val values: List<T>,
        private val allowedReads: Int = values.size
    ) : Iterable<T> {
        var iteratorCalls = 0
            private set
        var nextCalls = 0
            private set

        override fun iterator(): Iterator<T> {
            check(++iteratorCalls == 1) { "Input must only be traversed once" }
            return object : Iterator<T> {
                override fun hasNext(): Boolean = nextCalls < values.size
                override fun next(): T {
                    check(nextCalls < allowedReads) { "Must not read unpaired elements" }
                    return values[nextCalls++]
                }
            }
        }
    }
}
