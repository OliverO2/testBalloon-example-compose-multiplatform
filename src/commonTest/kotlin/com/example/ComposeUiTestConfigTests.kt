package com.example

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.onNodeWithText
import com.example.library.composeTest
import com.example.library.runComposeTest
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.coroutineContext
import de.infix.testBalloon.framework.core.testSuite
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.coroutines.ContinuationInterceptor
import kotlin.time.Duration.Companion.seconds

/**
 * Verifies that `runComposeTest` honors its [ComposeUiTestConfig], and that failures do not affect later tests.
 *
 * Tests run in order. A regression can show up as a run that never ends instead of a failed test.
 */
val ComposeUiTestConfigTests by testSuite {
    composeTest("default config") {
        assertTextShows()
    }

    composeTest(
        "default config with an element from TestConfig",
        testConfig = TestConfig.coroutineContext(CoroutineName("custom"))
    ) {
        check(currentCoroutineContext()[CoroutineName]?.name == "custom")
        assertTextShows()
    }

    test("custom context element") {
        runComposeTest(ComposeUiTestConfig(runTestContext = CoroutineName("custom"))) {
            check(currentCoroutineContext()[CoroutineName]?.name == "custom")
            assertTextShows()
        }
    }

    test("custom test dispatcher") {
        val dispatcher = StandardTestDispatcher()

        runComposeTest(ComposeUiTestConfig(runTestContext = dispatcher)) {
            check(currentCoroutineContext()[ContinuationInterceptor] === dispatcher)
            assertTextShows()
        }
    }

    test("custom timeout ends a test that suspends forever") {
        @Suppress("SuppressedCancellationException")
        runCatching {
            runComposeTest(ComposeUiTestConfig(testTimeout = 2.seconds)) {
                awaitCancellation()
            }
        }.onFailure {
            check(it::class.simpleName in setOf("UncompletedCoroutinesError", "AndroidComposeUiTestTimeoutException")) {
                "Unexpected error: $it"
            }
        }
    }

    composeTest("default config after a timeout") {
        assertTextShows()
    }

    test("failed assertion is reported") {
        @Suppress("SuppressedCancellationException")
        runCatching {
            // The default config shares the job of the enclosing test, which would fail as well.
            runComposeTest(ComposeUiTestConfig()) {
                setContent { Text("Hello") }

                onNodeWithText("Missing").assertExists()
            }
        }.onFailure {
            check(it is AssertionError && it.message?.contains("Missing") ?: false) { "Unexpected error: $it" }
        }.onSuccess {
            throw AssertionError("Did not fail as expected")
        }
    }

    composeTest("default config after a failed assertion") {
        assertTextShows()
    }
}

private fun ComposeUiTest.assertTextShows() {
    setContent { Text("Hello") }

    onNodeWithText("Hello").assertExists()
}
