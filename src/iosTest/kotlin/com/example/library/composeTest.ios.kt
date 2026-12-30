@file:OptIn(ObsoleteWorkersApi::class)

package com.example.library

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import de.infix.testBalloon.framework.core.Test
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext
import kotlin.native.concurrent.ObsoleteWorkersApi
import kotlin.native.concurrent.Worker

actual suspend fun Test.ExecutionScope.runComposeTest(
    config: ComposeUiTestConfig,
    action: suspend ComposeUiTest.() -> Unit
) {
    // WORKAROUND https://github.com/infix-de/testBalloon/issues/108
    // `runComposeUiTest` on iOS will block the startup thread unless invoked on that thread. We re-use the startup
    // thread in a way that avoids a deadlock with TestBalloon's top-level `runBlocking` invocation.
    // https://github.com/JetBrains/compose-multiplatform-core/blob/0cc79f170afcbba03fa52c60ff22a0b14735a2df/compose/ui/ui-test/src/darwinMain/kotlin/androidx/compose/ui/test/Synchronization.darwinMain.kt#L35-L48

    val outerCoroutineContext = currentCoroutineContext()

    // We remove the dispatcher from the configuration if it is using the outer coroutine context, to avoid scheduling
    // back to the wrong thread. We also remove its scheduler, as `runComposeUiTest` installs a test dispatcher with its
    // own scheduler via `runTest` and would reject having two different schedulers active at the same time.
    suspendCancellableCoroutine { continuation ->
        uiThreadWorker.executeAfter {
            continuation.resumeWith(
                runCatching {
                    @OptIn(ExperimentalTestApi::class)
                    runComposeUiTest(config = config.withoutDispatcherAndSchedulerOf(outerCoroutineContext)) {
                        action()
                    }
                }
            )
        }
    }
}

private fun ComposeUiTestConfig.withoutDispatcherAndSchedulerOf(
    otherCoroutineContext: CoroutineContext
): ComposeUiTestConfig {
    // If the configuration contains an individually supplied coroutine context, return it as is.
    if (runTestContext[ContinuationInterceptor] !== otherCoroutineContext[ContinuationInterceptor]) return this

    return ComposeUiTestConfig(
        effectContext = effectContext,
        runTestContext = runTestContext.minusKey(ContinuationInterceptor).minusKey(TestCoroutineScheduler),
        testTimeout = testTimeout,
        inputMode = inputMode,
        failurePolicy = failurePolicy,
        boundsAssertionTolerance = boundsAssertionTolerance
    )
}

@Suppress("DEPRECATION")
@OptIn(ExperimentalStdlibApi::class)
@EagerInitialization
private val uiThreadWorker = Worker.current // The startup thread will become the UI thread
