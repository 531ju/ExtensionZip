package com.kjj.extension.view

import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FindEditChildTest {
    private fun onUiThread(block: () -> Unit) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { block() }
    }

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun returnsFirstDirectEditText() = onUiThread {
        val root = FrameLayout(context)
        val first = EditText(context)
        root.addView(TextView(context))
        root.addView(first)
        root.addView(EditText(context))

        assertSame(first, root.findEditChild())
    }

    @Test
    fun returnsDeeplyNestedEditText() = onUiThread {
        val root = FrameLayout(context)
        val branch = FrameLayout(context)
        val nested = FrameLayout(context)
        val expected = EditText(context)
        root.addView(branch)
        branch.addView(nested)
        nested.addView(expected)

        assertSame(expected, root.findEditChild())
    }

    @Test
    fun skipsEmptyAndNonMatchingBranchesBeforeMatchingSibling() = onUiThread {
        val root = FrameLayout(context)
        val nonMatchingBranch = FrameLayout(context)
        val expected = EditText(context)
        root.addView(FrameLayout(context))
        nonMatchingBranch.addView(TextView(context))
        nonMatchingBranch.addView(FrameLayout(context))
        root.addView(nonMatchingBranch)
        root.addView(expected)

        assertSame(expected, root.findEditChild())
    }

    @Test
    fun returnsFirstDepthFirstMatchBeforeShallowerAndLaterMatches() = onUiThread {
        val root = FrameLayout(context)
        val firstBranch = FrameLayout(context)
        val nested = FrameLayout(context)
        val first = EditText(context)
        val laterBranch = FrameLayout(context)
        nested.addView(first)
        nested.addView(EditText(context))
        firstBranch.addView(nested)
        firstBranch.addView(EditText(context))
        root.addView(firstBranch)
        root.addView(EditText(context))
        laterBranch.addView(EditText(context))
        root.addView(laterBranch)

        assertSame(first, root.findEditChild())
    }

    @Test
    fun returnsNullForEmptyRoot() = onUiThread {
        assertNull(FrameLayout(context).findEditChild())
    }

    @Test
    fun returnsNullWhenNestedHierarchyHasNoEditText() = onUiThread {
        val root = FrameLayout(context)
        val branch = FrameLayout(context)
        root.addView(TextView(context))
        branch.addView(TextView(context))
        branch.addView(FrameLayout(context))
        root.addView(branch)

        assertNull(root.findEditChild())
    }
}
