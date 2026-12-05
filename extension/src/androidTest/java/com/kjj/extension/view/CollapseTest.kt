package com.kjj.extension.view

import android.content.Context
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup.LayoutParams
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CollapseTest {
    @Test fun wrapContentRestoresAfterShow() = checkCollapse(LayoutParams.WRAP_CONTENT, false)
    @Test fun fixedHeightRestoresAfterShow() = checkCollapse(180, false)
    @Test fun matchParentRestoresAfterShow() = checkCollapse(LayoutParams.MATCH_PARENT, false)
    @Test fun wrapContentRestoresAfterFadeIn() = checkCollapse(LayoutParams.WRAP_CONTENT, true)
    @Test fun fixedHeightRestoresAfterFadeIn() = checkCollapse(180, true)
    @Test fun matchParentRestoresAfterFadeIn() = checkCollapse(LayoutParams.MATCH_PARENT, true)

    @Test fun publicCollapseCompletesWithZeroDuration() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (parent, child) = fixture(LayoutParams.WRAP_CONTENT)
            measureAndLayout(parent, 400)
            child.collapse(duration = 0)
            assertEquals(View.GONE, child.visibility)
            assertEquals(LayoutParams.WRAP_CONTENT, child.layoutParams.height)
        }
    }

    private fun checkCollapse(originalHeight: Int, fadeIn: Boolean) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val (parent, child) = fixture(originalHeight)
            val params = child.layoutParams
            measureAndLayout(parent, 400)
            val initialHeight = child.measuredHeight
            val animator = child.createCollapseAnimator(duration = 1000).apply {
                interpolator = LinearInterpolator()
            }
            try {
                // Drive the production animator on the main thread: no sleeps, frame races,
                // duration-scale changes, or a zero-duration shortcut for the regression.
                animator.start()
                animator.setCurrentFraction(0.5f)
                assertEquals(View.VISIBLE, child.visibility)
                assertEquals(initialHeight - (initialHeight * 0.5f).toInt(), params.height)
                measureAndLayout(parent, 400)
                assertEquals(params.height, child.measuredHeight)

                animator.end()
                assertFalse(animator.isStarted)
                assertEquals(View.GONE, child.visibility)
                assertSame(params, child.layoutParams)
                assertEquals("Original height must survive an intermediate frame", originalHeight, params.height)
                assertEquals(100, params.width)

                // Change natural/parent size while hidden to prove sentinel restoration,
                // rather than merely restoring the old measured pixel height.
                child.desiredHeight = 210
                if (fadeIn) child.fadeIn() else child.visibility = View.VISIBLE
                measureAndLayout(parent, 520)
                val expected = when (originalHeight) {
                    LayoutParams.WRAP_CONTENT -> 210
                    LayoutParams.MATCH_PARENT -> 520
                    else -> originalHeight
                }
                assertEquals(View.VISIBLE, child.visibility)
                assertEquals(expected, child.measuredHeight)
                assertEquals(expected, child.height)
                assertEquals(originalHeight, params.height)
            } finally {
                animator.end()
                // Only dispose the fade-in animator; collapse cancellation is not tested/changed.
                child.animate().setListener(null).cancel()
            }
        }
    }

    private fun fixture(height: Int): Pair<FrameLayout, NaturalHeightView> {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val parent = FrameLayout(context)
        val child = NaturalHeightView(context)
        parent.addView(child, FrameLayout.LayoutParams(100, height))
        return parent to child
    }

    private fun measureAndLayout(parent: FrameLayout, height: Int) {
        parent.measure(
            MeasureSpec.makeMeasureSpec(300, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY)
        )
        parent.layout(0, 0, 300, height)
    }

    private class NaturalHeightView(context: Context) : View(context) {
        var desiredHeight = 120
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(resolveSize(100, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec))
        }
    }
}
