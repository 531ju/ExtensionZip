package com.kjj.extension.view

import android.content.Context
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup.LayoutParams
import android.widget.FrameLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpandTest {
    @Test
    fun fixedWidthUsesExactChildWidth() = checkMeasurement(
        width = 80, expectedMode = MeasureSpec.EXACTLY, expectedSize = 80,
        expectedWidth = 80, expectedHeight = 150
    )

    @Test
    fun matchParentSubtractsPaddingAndMargins() = checkMeasurement(
        width = LayoutParams.MATCH_PARENT, expectedMode = MeasureSpec.EXACTLY,
        expectedSize = 240, expectedWidth = 240, expectedHeight = 50
    )

    @Test
    fun wrapContentAllowsIntrinsicWidthBelowAvailableSpace() = checkMeasurement(
        width = LayoutParams.WRAP_CONTENT, expectedMode = MeasureSpec.AT_MOST,
        expectedSize = 240, expectedWidth = 120, expectedHeight = 100
    )

    @Test
    fun wrapContentCapsIntrinsicWidthAtAvailableSpace() = checkMeasurement(
        width = LayoutParams.WRAP_CONTENT, expectedMode = MeasureSpec.AT_MOST,
        expectedSize = 240, expectedWidth = 240, expectedHeight = 50,
        desiredWidth = 400
    )

    @Test
    fun matchParentUsesResolvedRelativeMarginsInRtl() = checkMeasurement(
        width = LayoutParams.MATCH_PARENT, expectedMode = MeasureSpec.EXACTLY,
        expectedSize = 240, expectedWidth = 240, expectedHeight = 50,
        relativeMargins = true
    )

    @Test
    fun zeroWidthRetainsLegacyFullParentWidth() = checkMeasurement(
        width = 0, expectedMode = MeasureSpec.EXACTLY, expectedSize = 300,
        expectedWidth = 300, expectedHeight = 40
    )

    private fun checkMeasurement(
        width: Int,
        expectedMode: Int,
        expectedSize: Int,
        expectedWidth: Int,
        expectedHeight: Int,
        desiredWidth: Int = 120,
        relativeMargins: Boolean = false
    ) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val parent = FrameLayout(context).apply {
                layoutDirection = if (relativeMargins) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
                setPadding(11, 0, 19, 0)
            }
            val params = FrameLayout.LayoutParams(width, LayoutParams.WRAP_CONTENT).apply {
                if (relativeMargins) {
                    marginStart = 7
                    marginEnd = 23
                } else {
                    leftMargin = 7
                    rightMargin = 23
                }
            }
            val child = WidthSensitiveView(context, desiredWidth).apply {
                visibility = View.GONE
            }
            parent.addView(child, params)
            parent.measure(
                MeasureSpec.makeMeasureSpec(300, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(500, MeasureSpec.EXACTLY)
            )
            parent.layout(0, 0, 300, 500)
            // GONE children need not have their relative margins resolved by a layout pass.
            params.resolveLayoutDirection(if (relativeMargins) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR)
            if (relativeMargins) {
                assertEquals(23, params.leftMargin)
                assertEquals(7, params.rightMargin)
            }

            // Zero duration completes synchronously; no frame timing, sleeps or global settings.
            child.expand(duration = 0)

            assertEquals(expectedMode, MeasureSpec.getMode(child.lastWidthSpec))
            assertEquals(expectedSize, MeasureSpec.getSize(child.lastWidthSpec))
            assertEquals(expectedWidth, child.measuredWidth)
            assertEquals(expectedHeight, child.measuredHeight)
            assertEquals(View.VISIBLE, child.visibility)
            assertEquals(LayoutParams.WRAP_CONTENT, child.layoutParams.height)
        }
    }

    private class WidthSensitiveView(context: Context, private val desiredWidth: Int) : View(context) {
        var lastWidthSpec = 0
            private set

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            lastWidthSpec = widthMeasureSpec
            val width = resolveSize(desiredWidth, widthMeasureSpec)
            // Fixed content area makes the natural height depend deterministically on width.
            setMeasuredDimension(width, (12000 + width.coerceAtLeast(1) - 1) / width.coerceAtLeast(1))
        }
    }
}
