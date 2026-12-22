import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.5.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
    id("com.android.kotlin.multiplatform.library") version "9.5.3"
    id("de.infix.testBalloon") version "1.2.1"
    id("com.gradleup.tapmoc") version "0.5.0"
}

@OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
val kotlinVersion: String = kotlin.compilerVersion.get()
val composeMultiplatformVersion = "1.13.0"
val testBalloonVersion = "1.2.1"
val androidxTestVersion = "1.7.0"

tapmoc {
    kotlin(kotlinVersion)
}

kotlin {
    jvm()

    android {
        namespace = "org.example.android.multiplatform.library"
        compileSdk {
            version = release(37) { minorApiLevel = 2 }
        }
        minSdk = 26

        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            managedDevices {
                localDevices {
                    @Suppress("UnstableApiUsage")
                    create("pixel2api30") {
                        device = "Pixel 2"
                        apiLevel = 30
                        systemImageSource = "aosp"
                    }
                }
            }
        }
    }

    iosSimulatorArm64()

    sourceSets {
        commonTest {
            dependencies {
                implementation("org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion")
                implementation("de.infix.testBalloon:testBalloon-framework-core:$testBalloonVersion")
                implementation("org.jetbrains.compose.ui:ui-test:$composeMultiplatformVersion")
                implementation("org.jetbrains.compose.material3:material3:$composeMultiplatformVersion")
            }
        }

        // named("androidHostTest") {
        //     dependencies {
        //         implementation(libs.junit.junit4)
        //         implementation("de.infix.testBalloon:testBalloon-integration-robolectric:$testBalloonVersion")
        //         implementation(libs.androidx.test.core)
        //     }
        // }

        named("androidDeviceTest") {
            dependencies {
                implementation("androidx.test:runner:$androidxTestVersion")
                implementation("androidx.compose.ui:ui-test-manifest:$composeMultiplatformVersion")
            }
        }
    }
}
