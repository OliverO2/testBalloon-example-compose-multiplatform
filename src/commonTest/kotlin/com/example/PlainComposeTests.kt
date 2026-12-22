package com.example

import androidx.compose.material3.Text
import androidx.compose.ui.test.onNodeWithText
import com.example.library.composeTest
import de.infix.testBalloon.framework.core.testSuite

val PlainComposeTests by testSuite {
    composeTest("a text shows") {
        setContent { Text("Hello") }

        onNodeWithText("Hello").assertExists()
    }
}
