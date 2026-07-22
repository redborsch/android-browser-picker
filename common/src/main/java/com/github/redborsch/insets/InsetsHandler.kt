package com.github.redborsch.insets

import android.annotation.SuppressLint
import android.view.View
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.InsetsType
import com.github.redborsch.window.currentWindowBounds

fun interface InsetsTypesProvider {
    @InsetsType
    fun provideInsetsTypes(): Int
}

internal abstract class AbstractInsetsHandler(
    private val insetsTypesProvider: InsetsTypesProvider,
    private val strategy: InsetStrategy,
) : OnApplyWindowInsetsListener {

    override fun onApplyWindowInsets(
        v: View,
        windowInsets: WindowInsetsCompat
    ): WindowInsetsCompat {
        val locations = provideLocations(v)
        val insets = windowInsets.getInsets(insetsTypesProvider.provideInsetsTypes())
        strategy.applyInsets(v, locations, insets)
        return windowInsets
    }

    protected abstract fun provideLocations(v: View): InsetLocation
}

internal class InsetsHandler(
    insetsTypesProvider: InsetsTypesProvider,
    strategy: InsetStrategy,
    private val locations: InsetLocation,
) : AbstractInsetsHandler(insetsTypesProvider, strategy) {

    override fun provideLocations(v: View): InsetLocation = locations
}

internal class NonFullScreenInsetsHandler(
    insetsTypesProvider: InsetsTypesProvider,
    strategy: InsetStrategy,
) : AbstractInsetsHandler(insetsTypesProvider, strategy) {

    @SuppressLint("RestrictedApi")
    override fun provideLocations(v: View): InsetLocation {
        var locationFlags = InsetLocation.BOTTOM
        if (v.occupiesFullWidth) {
            locationFlags += InsetLocation { LEFT + RIGHT }
        }
        return locationFlags
    }

    private inline val View.occupiesFullWidth: Boolean
        get() = context.currentWindowBounds.width() == width
}
