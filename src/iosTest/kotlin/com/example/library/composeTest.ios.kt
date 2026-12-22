@file:OptIn(ObsoleteWorkersApi::class)

package com.example.library

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import de.infix.testBalloon.framework.core.Test
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.native.concurrent.ObsoleteWorkersApi
import kotlin.native.concurrent.Worker

actual suspend fun Test.ExecutionScope.runComposeTest(
    config: ComposeUiTestConfig,
    action: suspend ComposeUiTest.() -> Unit
) = suspendCancellableCoroutine { continuation ->
    uiThreadWorker.executeAfter {
        continuation.resumeWith(
            runCatching {
                @OptIn(ExperimentalTestApi::class)
                runComposeUiTest(config = ComposeUiTestConfig(testTimeout = config.testTimeout)) { action() }
            }
        )
    }
}

@Suppress("DEPRECATION")
@OptIn(ExperimentalStdlibApi::class)
@EagerInitialization
private val uiThreadWorker = Worker.current // The startup thread will become the UI thread
