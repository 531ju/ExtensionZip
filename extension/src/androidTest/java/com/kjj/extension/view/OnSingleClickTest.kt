package com.kjj.extension.view

import android.os.SystemClock
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnSingleClickTest {
    private fun onUiThread(block: () -> Unit) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { block() }
    }

    private fun newView() = View(InstrumentationRegistry.getInstrumentation().targetContext)

    @Test
    fun firstClickRunsAndClickAfterIntervalRunsAgain() = onUiThread {
        val view = newView()
        var calls = 0
        view.onSingleClick { calls++ }
        view.performClick()
        assertEquals(1, calls)
        SystemClock.sleep(401L)
        view.performClick()
        assertEquals(2, calls)
    }

    @Test
    fun separateViewsHaveIndependentListeners() = onUiThread {
        val first = newView()
        val second = newView()
        var firstCalls = 0
        var secondCalls = 0
        first.onSingleClick { firstCalls++ }
        second.onSingleClick { secondCalls++ }
        first.performClick()
        second.performClick()
        assertEquals(1, firstCalls)
        assertEquals(1, secondCalls)
    }

    @Test
    fun registeringAgainReplacesListenerAndResetsInterval() = onUiThread {
        val view = newView()
        var oldCalls = 0
        var newCalls = 0
        view.onSingleClick { oldCalls++ }
        view.performClick()
        view.onSingleClick { newCalls++ }
        view.performClick()
        assertEquals(1, oldCalls)
        assertEquals(1, newCalls)
    }
}
