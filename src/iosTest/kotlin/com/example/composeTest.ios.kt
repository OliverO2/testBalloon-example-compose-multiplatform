@file:OptIn(ObsoleteWorkersApi::class)

package com.example

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.native.concurrent.ObsoleteWorkersApi
import kotlin.native.concurrent.Worker

internal actual suspend fun runComposeTest(config: ComposeUiTestConfig, action: suspend ComposeUiTest.() -> Unit) =
    suspendCancellableCoroutine { continuation ->
        uiThreadWorker.executeAfter {
            @OptIn(ExperimentalTestApi::class)
            continuation.resumeWith(
                runCatching {
                    runComposeUiTest(config = ComposeUiTestConfig(testTimeout = config.testTimeout)) { action() }
                }
            )
        }
    }

@Suppress("DEPRECATION")
@OptIn(ExperimentalStdlibApi::class)
@EagerInitialization
private val uiThreadWorker = Worker.current // The startup thread will become the UI thread
