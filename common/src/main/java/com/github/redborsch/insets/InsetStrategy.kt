package com.github.redborsch.insets

import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.Insets
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.github.redborsch.insets.InsetLocation.Companion.BOTTOM
import com.github.redborsch.insets.InsetLocation.Companion.LEFT
import com.github.redborsch.insets.InsetLocation.Companion.RIGHT
import com.github.redborsch.insets.InsetLocation.Companion.TOP

internal interface InsetStrategy {
    fun applyInsets(view: View, locations: InsetLocation, insets: Insets)
}

internal class PaddingStrategy(
    view: View?,
) : InsetStrategy {

    private var existingLeft: Int = 0
    private var existingTop: Int = 0
    private var existingRight: Int = 0
    private var existingBottom: Int = 0

    init {
        if (view != null) {
            existingLeft = view.paddingLeft
            existingTop = view.paddingTop
            existingRight = view.paddingRight
            existingBottom = view.paddingBottom
        }
    }

    override fun applyInsets(view: View, locations: InsetLocation, insets: Insets) {
        with(view) {
            updatePadding(
                left = locations.apply(LEFT, existingLeft + insets.left, paddingLeft),
                top = locations.apply(TOP, existingTop + insets.top, paddingTop),
                right = locations.apply(RIGHT, existingRight + insets.right, paddingRight),
                bottom = locations.apply(BOTTOM, existingBottom + insets.bottom, paddingBottom),
            )
        }
    }
}

internal class MarginStrategy(
    view: View?,
) : InsetStrategy {

    private var existingLeft: Int = 0
    private var existingTop: Int = 0
    private var existingRight: Int = 0
    private var existingBottom: Int = 0

    init {
        if (view != null) {
            val existingMargins = view.layoutParams as ViewGroup.MarginLayoutParams
            existingMargins.run {
                existingLeft = leftMargin
                existingTop = topMargin
                existingRight = rightMargin
                existingBottom = bottomMargin
            }
        }
    }

    override fun applyInsets(view: View, locations: InsetLocation, insets: Insets) {
        view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            leftMargin = locations.apply(LEFT, existingLeft + insets.left, leftMargin)
            topMargin = locations.apply(TOP, existingTop + insets.top, topMargin)
            rightMargin = locations.apply(RIGHT, existingRight + insets.right, rightMargin)
            bottomMargin = locations.apply(BOTTOM, existingBottom + insets.bottom, bottomMargin)
        }
    }
}
