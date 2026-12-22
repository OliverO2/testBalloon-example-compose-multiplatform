package com.example

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest

internal actual suspend fun runComposeTest(config: ComposeUiTestConfig, action: suspend ComposeUiTest.() -> Unit) =
    @OptIn(ExperimentalTestApi::class)
    runComposeUiTest(config = config) { action() }
