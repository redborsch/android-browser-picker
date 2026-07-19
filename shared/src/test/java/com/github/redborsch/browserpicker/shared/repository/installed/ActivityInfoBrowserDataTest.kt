package com.github.redborsch.browserpicker.shared.repository.installed

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ActivityInfoBrowserDataTest {

    private val mockPackageManager = mock<PackageManager>()
    private val mockContext = mock<Context> {
        on { packageManager } doReturn mockPackageManager
    }

    private val mockActivityInfo = mock<ActivityInfo> {
        on { loadLabel(mockPackageManager) } doAnswer {
            // Forces a new string instance on each call
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
            java.lang.String(TEST_BROWSER_NAME)
        }
    }

    private val browserData = ActivityInfoBrowserData(mockActivityInfo, false)

    @Test
    fun `browser name is cached`() = runTest {
        val result1 = browserData.getName(mockContext)
        val result2 = browserData.getName(mockContext)

        assertEquals(TEST_BROWSER_NAME, result1)
        assertSame(result1, result2)
        verify(mockActivityInfo).loadLabel(mockPackageManager)
    }

    companion object {
        private const val TEST_BROWSER_NAME = "Some Browser Name"
    }
}