package com.example

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import de.infix.testBalloon.framework.core.TestConfig
import de.infix.testBalloon.framework.core.TestSuiteScope
import de.infix.testBalloon.framework.shared.TestElementName
import de.infix.testBalloon.framework.shared.TestRegistering
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlin.time.Duration.Companion.seconds

@TestRegistering
fun TestSuiteScope.composeTest(
    @TestElementName name: String,
    testConfig: TestConfig = TestConfig,
    action: suspend ComposeUiTest.() -> Unit
) = test(name) {
    runComposeTest(
        config = ComposeUiTestConfig(
            runTestContext = coroutineContext.minusKey(CoroutineExceptionHandler.Key),
            testTimeout = testTimeout ?: 60.seconds
        )
    ) {
        action()
    }
}

internal expect suspend fun runComposeTest(config: ComposeUiTestConfig, action: suspend ComposeUiTest.() -> Unit)
