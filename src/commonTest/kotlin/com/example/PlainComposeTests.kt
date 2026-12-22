package com.example

import androidx.compose.material3.Text
import androidx.compose.ui.test.onNodeWithText
import de.infix.testBalloon.framework.core.testSuite

val PlainComposeTests by testSuite {
    composeTest("a text shows") {
        setContent { Text("Hallo") }

        onNodeWithText("Hallo").assertExists()
    }
}
