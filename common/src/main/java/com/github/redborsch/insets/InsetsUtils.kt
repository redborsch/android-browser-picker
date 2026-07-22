package com.github.redborsch.insets

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Build
import android.view.Window
import androidx.annotation.ColorInt
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.internal.EdgeToEdgeUtils

fun Activity.enableEdgeToEdge(
    @ColorInt statusBarOverlapBackgroundColor: Int? = null,
    @ColorInt navigationBarOverlapBackgroundColor: Int? = null,
) {
    applyEdgeToEdgePatches(
        window,
        statusBarOverlapBackgroundColor,
        navigationBarOverlapBackgroundColor,
    )
}

@SuppressLint("RestrictedApi")
fun applyEdgeToEdgePatches(
    window: Window,
    @ColorInt statusBarOverlapBackgroundColor: Int? = null,
    @ColorInt navigationBarOverlapBackgroundColor: Int? = null,
) {
    // WindowCompat.enableEdgeToEdge(window) - Has issues on different Android versions!
    EdgeToEdgeUtils.applyEdgeToEdge(
        window,
        true,
        statusBarOverlapBackgroundColor,
        navigationBarOverlapBackgroundColor,
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = false
    }
}

@PublishedApi
@WindowInsetsCompat.Type.InsetsType
internal val defaultInsetsTypes: Int get() =
    WindowInsetsCompat.Type.systemBars() or
            WindowInsetsCompat.Type.displayCutout()

inline fun applyInsets(
    insetsTypes: Int = defaultInsetsTypes,
    block: AbstractInsetsHelper.() -> Unit,
) {
    InsetsHelper(insetsTypes).run(block)
}

@PublishedApi
internal class InsetsHelper(
    @param:WindowInsetsCompat.Type.InsetsType
    private val insetsTypes: Int,
) : AbstractInsetsHelper(), InsetsTypesProvider {

    override fun provideInsetsTypes(): Int = insetsTypes
}
