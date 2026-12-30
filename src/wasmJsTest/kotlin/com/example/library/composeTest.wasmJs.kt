package com.example.library

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import de.infix.testBalloon.framework.core.Test
import kotlinx.coroutines.await
import kotlin.js.Promise

@OptIn(ExperimentalTestApi::class, ExperimentalWasmJsInterop::class)
actual suspend fun Test.ExecutionScope.runComposeTest(
    config: ComposeUiTestConfig,
    action: suspend ComposeUiTest.() -> Unit
) {
    // Cf. TestBalloon's TestScope.runTestAwaitingCompletion
    @Suppress("CAST_NEVER_SUCCEEDS")
    (runComposeUiTest(config = config) { action() } as Promise<JsAny>).await<Unit>()
}
