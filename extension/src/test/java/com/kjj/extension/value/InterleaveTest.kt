package com.kjj.extension.value

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class InterleaveTest {
    @Test fun alternatesAndPreservesRemainder() {
        assertEquals(listOf(1, 4, 2, 5, 3), listOf(1, 2, 3).interleave(listOf(4, 5)))
        assertEquals(listOf(1, 3, 2, 4, 5), listOf(1, 2).interleave(listOf(3, 4, 5)))
        assertEquals(listOf(1, 3, 2, 4), listOf(1, 2).interleave(listOf(3, 4)))
    }

    @Test fun handlesEmptyNullAndDuplicateValues() {
        assertEquals(emptyList<Int>(), emptyList<Int>().interleave(emptyList()))
        assertEquals(listOf(1, 2), emptyList<Int>().interleave(listOf(1, 2)))
        assertEquals(listOf(1, 2), listOf(1, 2).interleave(emptyList()))
        assertEquals(listOf(null, 1, null, 1), listOf(null, null).interleave(listOf(1, 1)))
    }

    @Test fun consumesEachSingleUseIterableOnce() {
        fun singleUse(values: List<Int>): Iterable<Int> {
            var used = false
            return Iterable { check(!used); used = true; values.iterator() }
        }
        assertEquals(listOf(1, 3, 2), singleUse(listOf(1, 2)).interleave(singleUse(listOf(3))))
    }

    @Test fun propagatesIteratorFailure() {
        val failure = IllegalStateException("failure")
        val broken = Iterable<Int> { throw failure }
        try {
            listOf(1).interleave(broken)
            throw AssertionError("expected failure")
        } catch (actual: IllegalStateException) {
            assertSame(failure, actual)
        }
    }
}
