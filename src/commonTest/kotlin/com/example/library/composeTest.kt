package com.example.library

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import de.infix.testBalloon.framework.core.Test
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.TestSuiteScope
import de.infix.testBalloon.framework.shared.TestRegistering
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlin.time.Duration.Companion.seconds

@TestRegistering
fun TestSuiteScope.composeTest(
    name: String,
    testConfig: TestConfig = TestConfig,
    action: suspend ComposeUiTest.() -> Unit
) = test(name = name, testConfig = testConfig) {
    runComposeTest {
        action()
    }
}

expect suspend fun Test.ExecutionScope.runComposeTest(
    config: ComposeUiTestConfig = ComposeUiTestConfig(
        runTestContext = coroutineContext.minusKey(CoroutineExceptionHandler.Key),
        testTimeout = testTimeout ?: 60.seconds
    ),
    action: suspend ComposeUiTest.() -> Unit
)
