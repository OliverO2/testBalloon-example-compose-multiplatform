## TestBalloon ♥️ Compose Multiplatform

This project shows how to use TestBalloon with the experimental Compose Multiplatform testing API for these targets:

* Android
* iOS
* Desktop (JVM)
* Browser (JS, Wasm/JS)

The `commonTest` source set contains

* [library/composeTest.kt](src/commonTest/kotlin/com/example/library/composeTest.kt), a set of two reusable library functions,
* [PlainComposeTests.kt](src/commonTest/kotlin/com/example/PlainComposeTests.kt), an example test suite.

The target-specific source sets contain the respective platform-dependent implementations as usual.

A self-contained [build script](build.gradle.kts) tailors the source set hierarchy for minimum redundancy.

Feel free to copy and reuse as required.
