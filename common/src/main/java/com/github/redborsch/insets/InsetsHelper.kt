package com.github.redborsch.insets

import android.view.View
import androidx.core.view.ViewCompat

abstract class AbstractInsetsHelper protected constructor() : InsetsTypesProvider {

    private inline val insetsTypesProvider get() = this

    inline fun View.asPaddings(
        keepExisting: Boolean = false,
        block: InsetLocationProvider,
    ) = asPaddings(InsetLocation.block(), keepExisting)

    inline fun View.asMargins(
        keepExisting: Boolean = false,
        block: InsetLocationProvider,
    ) = asMargins(InsetLocation.block(), keepExisting)

    @PublishedApi
    internal fun View.asPaddings(
        locations: InsetLocation,
        keepExisting: Boolean,
    ) {
        val view = if (keepExisting) this else null
        applyInsetsHandler(
            InsetsHandler(insetsTypesProvider, PaddingStrategy(view), locations),
        )
    }

    @PublishedApi
    internal fun View.asMargins(
        locations: InsetLocation,
        keepExisting: Boolean,
    ) {
        val view = if (keepExisting) this else null
        applyInsetsHandler(
            InsetsHandler(insetsTypesProvider, MarginStrategy(view), locations),
        )
    }

    /**
     * The difference with [asPaddings] is that this function takes into account that
     * bottom sheets potentially might have maximum width set and not occupy the entire screen width.
     * The paddings are applied only if the bottom sheet occupies the entire window (or screen).
     */
    fun View.forBottomSheet() {
        applyInsetsHandler(
            NonFullScreenInsetsHandler(insetsTypesProvider, PaddingStrategy(null)),
        )
    }

    // This makes sense as we replace one function with another.
    @Suppress("NOTHING_TO_INLINE")
    private inline fun View.applyInsetsHandler(insetsHandler: AbstractInsetsHandler) {
        ViewCompat.setOnApplyWindowInsetsListener(this, insetsHandler)
    }
}