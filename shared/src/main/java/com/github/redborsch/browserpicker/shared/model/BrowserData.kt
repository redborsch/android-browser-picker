package com.github.redborsch.browserpicker.shared.model

import android.content.Context
import android.graphics.drawable.Drawable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.selects.select
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

interface BrowserData {

    val packageName: String

    val isNonBrowserApplication: Boolean

    suspend fun getName(context: Context): CharSequence

    suspend fun loadIcon(context: Context): Drawable?
}

@OptIn(ExperimentalCoroutinesApi::class)
suspend fun BrowserData.getNameWithTimeout(
    context: Context,
    timeout: Duration = 100.milliseconds,
): CharSequence = coroutineScope {
    loadBrowserNameWithFallback(
        context,
        browserData = this@getNameWithTimeout,
        timeout,
    ).let { (name, continuation) ->
        continuation?.cancel()
        name
    }
}

/**
 * Attempts to load the browser name within the given [timeout]. If the name is not loaded within
 * this time - some fallback name is returned (browser package name at the moment) and the
 * continuation [Deferred] is returned which can be used to wait until the actual name is loaded.
 *
 * Note that the returned [Deferred] is started within the current [CoroutineScope] and **must be**
 * explicitly canceled to prevent holding the scope.
 */
@OptIn(ExperimentalCoroutinesApi::class)
suspend fun CoroutineScope.loadBrowserNameWithFallback(
    context: Context,
    browserData: BrowserData,
    timeout: Duration,
): Pair<CharSequence, Deferred<CharSequence>?> {
    val browserNameAsync = async {
        browserData.getName(context)
    }
    return select {
        browserNameAsync.onAwait {
            it to null
        }
        onTimeout(timeout) {
            browserData.packageName to browserNameAsync
        }
    }
}
