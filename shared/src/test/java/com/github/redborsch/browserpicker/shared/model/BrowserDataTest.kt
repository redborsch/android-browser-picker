package com.github.redborsch.browserpicker.shared.model

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.fail
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

abstract class BrowserDataTest {

    protected val mockContext = mock<Context>()

    protected val mockBrowserData = mock<BrowserData> {
        on { packageName } doReturn TEST_PACKAGE_NAME
    }

    class GetNameWithTimeoutTest : BrowserDataTest() {

        @Test
        fun `returns the fallback name if the original one takes too long to fetch`() = runTest {
            mockNameFetchingFailure(5.milliseconds)

            val result = mockBrowserData.getNameWithTimeout(mockContext, 1.milliseconds)

            assertEquals(TEST_PACKAGE_NAME, result)
        }

        @Test
        fun `returns the original name if fetching is fast enough`() = runTest {
            mockNameFetchSuccess(0.milliseconds)

            val result = mockBrowserData.getNameWithTimeout(mockContext, 100.milliseconds)

            assertEquals(TEST_BROWSER_NAME, result)
        }
    }

    class LoadBrowserNameWithFallbackTest : BrowserDataTest() {

        @Test
        fun `returns fallback name within the given timeout`() = runTest {
            mockNameFetchingFailure(5.milliseconds)

            val (name, continuation) = loadBrowserNameWithFallback(mockContext, mockBrowserData, 1.milliseconds)

            assertEquals(TEST_PACKAGE_NAME, name)
            assertNotNull(continuation)
            continuation.cancel()
        }

        @Test
        fun `returns actual name within the given timeout if fetching is fast enough`() = runTest {
            mockNameFetchSuccess(0.milliseconds)

            val (name, continuation) = loadBrowserNameWithFallback(mockContext, mockBrowserData, 1.milliseconds)

            assertEquals(TEST_BROWSER_NAME, name)
            assertNull(continuation)
        }

        @Test
        fun `allows to fetch actual name after the timeout`() = runTest {
            mockNameFetchSuccess(5.milliseconds)

            val (name, continuation) = loadBrowserNameWithFallback(mockContext, mockBrowserData, 1.milliseconds)

            assertEquals(TEST_PACKAGE_NAME, name)
            assertNotNull(continuation)
            assertEquals(TEST_BROWSER_NAME, continuation.await())
        }
    }

    protected fun mockNameFetchingFailure(after: Duration) {
        whenever { mockBrowserData.getName(mockContext) } doSuspendableAnswer {
            delay(after)
            fail("Should not return")
        }
    }

    protected fun mockNameFetchSuccess(delay: Duration) {
        whenever { mockBrowserData.getName(mockContext) } doSuspendableAnswer {
            delay(delay)
            TEST_BROWSER_NAME
        }
    }

    companion object {
        private const val TEST_PACKAGE_NAME = "test.package.name"
        private const val TEST_BROWSER_NAME = "Some browser name"
    }
}