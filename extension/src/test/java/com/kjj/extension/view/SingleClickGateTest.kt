package com.kjj.extension.view

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SingleClickGateTest {
    @Test
    fun firstClickAtZeroIsAccepted() {
        assertTrue(SingleClickGate().tryAccept(0L))
    }

    @Test
    fun repeatedClickAtZeroIsBlocked() {
        val gate = SingleClickGate()
        assertTrue(gate.tryAccept(0L))
        assertFalse(gate.tryAccept(0L))
    }

    @Test
    fun strictBoundaryIsPreserved() {
        for (interval in listOf(399L, 400L, 401L)) {
            val gate = SingleClickGate()
            assertTrue(gate.tryAccept(1_000L))
            if (interval <= 400L) {
                assertFalse("interval=$interval", gate.tryAccept(1_000L + interval))
            } else {
                assertTrue("interval=$interval", gate.tryAccept(1_000L + interval))
            }
        }
    }

    @Test
    fun blockedClicksDoNotMoveTheLastAcceptedTime() {
        val gate = SingleClickGate()
        assertTrue(gate.tryAccept(0L))
        assertFalse(gate.tryAccept(399L))
        assertFalse(gate.tryAccept(400L))
        assertTrue(gate.tryAccept(401L))
        assertFalse(gate.tryAccept(800L))
        assertFalse(gate.tryAccept(801L))
        assertTrue(gate.tryAccept(802L))
    }

    @Test
    fun independentInstancesDoNotShareClickState() {
        val first = SingleClickGate()
        val second = SingleClickGate()
        assertTrue(first.tryAccept(0L))
        assertTrue(second.tryAccept(0L))
        assertFalse(first.tryAccept(400L))
        assertTrue(second.tryAccept(401L))
        assertTrue(first.tryAccept(401L))
    }
}
