package com.kjj.extension.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import android.view.ViewGroup.MarginLayoutParams
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible

fun View.fadeOut(animationEndListener : (() -> Unit)? = null) {
    val shortAnimationDuration =
        context.resources.getInteger(android.R.integer.config_mediumAnimTime).toLong()
    alpha = 1f

    animate()
        .alpha(0f)
        .setDuration(shortAnimationDuration)
        .setListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                if(alpha == 0f) {
                    isVisible = false
                }
                animationEndListener?.invoke()
            }
        })
}

fun View.fadeIn(
    animationEndListener: (() -> Unit)? = null
) {
    val animDuration = context.resources.getInteger(android.R.integer.config_mediumAnimTime).toLong()

    alpha = 0f
    isVisible = true

    animate()
        .alpha(1f)
        .setDuration(animDuration)
        .setListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                if(alpha == 1f) {
                    isVisible = true
                }
                animationEndListener?.invoke()
            }
        })
}

fun View.expand(
    duration: Long = 100
) {
    val parentView = parent as View
    val parentWidthMeasureSpec = MeasureSpec.makeMeasureSpec(parentView.width, MeasureSpec.EXACTLY)
    val params = layoutParams
    val widthMeasureSpec = if (params.width == 0) {
        // Preserve the legacy fallback; resolving weights/constraints is the parent's job.
        parentWidthMeasureSpec
    } else {
        val margins = params as? MarginLayoutParams
        val horizontalInsets = parentView.paddingLeft + parentView.paddingRight +
            (margins?.leftMargin ?: 0) + (margins?.rightMargin ?: 0)
        ViewGroup.getChildMeasureSpec(parentWidthMeasureSpec, horizontalInsets, params.width)
    }
    val wrapContentMeasureSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    measure(widthMeasureSpec, wrapContentMeasureSpec)

    val targetHeight = measuredHeight

    layoutParams.height = 0
    isVisible = true

    ValueAnimator.ofFloat(0f, 1f).apply {
        addUpdateListener {
            val value = it.animatedValue as Float

            layoutParams.height = if(value == 1f) {
                LayoutParams.WRAP_CONTENT
            }else {
                (targetHeight * value).toInt()
            }

            requestLayout()
        }

        this.duration = duration
    }?.run {
        start()
    }
}

fun View.collapse(
    duration: Long = 100
) {
    createCollapseAnimator(duration).start()
}

// Internal seam for deterministic intermediate and terminal animation frames in tests.
internal fun View.createCollapseAnimator(duration: Long): ValueAnimator {
    val initHeight = measuredHeight
    val originalHeight = layoutParams.height

    return ValueAnimator.ofFloat(0f, 1f).apply {
        addUpdateListener {
            val value = it.animatedValue as Float

            if(value == 1f) {
                isVisible = false
                // Animation pixels must not replace the caller's layout sizing policy.
                layoutParams.height = originalHeight
            }else {
                layoutParams.height = initHeight - (initHeight * value).toInt()
            }

            requestLayout()
        }

        this.duration = duration
    }
}

fun View.getCurrentBackgroundColor(): Int? {
    return when(val backgroundDrawable = background) {
        is ColorDrawable -> backgroundDrawable.color
        else            -> null
    }
}

fun View.changeColorAnimation(animDuration: Long, endColor: Int) {
    getCurrentBackgroundColor()?.takeIf { color->
        color!=endColor
    }?.let { current->
        ValueAnimator.ofObject(ArgbEvaluator(), current, ContextCompat.getColor(context, endColor)).apply {
            addUpdateListener { animator->
                setBackgroundColor(animator.animatedValue as Int)
            }
            duration = animDuration
        }?.run {
            start()
        }
    }?: setBackgroundColor(ContextCompat.getColor(context, endColor))
}