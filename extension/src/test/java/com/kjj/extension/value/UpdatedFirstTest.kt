package com.kjj.extension.value

import org.junit.Assert.*
import org.junit.Test

class UpdatedFirstTest {
    @Test fun updatesOnlyFirstMatchAndPreservesSource() {
        val source = mutableListOf(1, 2, 2, 3)
        var checks = 0
        var updates = 0
        val result = source.updatedFirst({ checks++; it == 2 }) {
            updates++
            it * 10
        }
        assertEquals(listOf(1, 20, 2, 3), result)
        assertEquals(listOf(1, 2, 2, 3), source)
        assertEquals(2, checks)
        assertEquals(1, updates)
    }

    @Test fun skipsTransformAndReusesListWhenMissing() {
        for (source in listOf(emptyList(), listOf(1, 2))) {
            assertSame(source, source.updatedFirst({ it == 3 }) { error("Unexpected update") })
        }
    }

    @Test fun supportsNullAtEitherBoundary() {
        val source = listOf(null, "b", null)
        assertEquals(listOf("a", "b", null), source.updatedFirst({ it == null }) { "a" })
        assertEquals(listOf("a", null), listOf<String?>("a", "b").updatedFirst({ it == "b" }) { null })
    }
}
