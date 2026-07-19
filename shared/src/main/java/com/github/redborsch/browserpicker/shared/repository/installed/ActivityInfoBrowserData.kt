package com.github.redborsch.browserpicker.shared.repository.installed

import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.drawable.Drawable
import com.github.redborsch.browserpicker.shared.model.BrowserData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ActivityInfoBrowserData(
    private val activityInfo: ActivityInfo,
    override val isNonBrowserApplication: Boolean,
) : BrowserData {

    override val packageName: String
        get() = activityInfo.packageName

    @Volatile
    private var cachedName: CharSequence? = null

    override suspend fun getName(context: Context): CharSequence =
        cachedName ?: context.loadName().also {
            cachedName = it
        }

    override suspend fun loadIcon(context: Context): Drawable? = context.loadIcon()

    private suspend fun Context.loadName(): CharSequence = withContext(Dispatchers.Default) {
        activityInfo.loadLabel(packageManager)
    }

    @JvmName("loadIconFromContext")
    private suspend fun Context.loadIcon() = withContext(Dispatchers.Default) {
        activityInfo.loadIcon(packageManager)
    }
}
