import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.plugin.KotlinHierarchyTemplate

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.5.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0"
    id("org.jetbrains.compose") version "1.13.0"
    id("com.android.kotlin.multiplatform.library") version "9.4.1"
    id("de.infix.testBalloon") version "1.2.1"
    id("com.gradleup.tapmoc") version "0.5.0"
}

@OptIn(ExperimentalBuildToolsApi::class, ExperimentalKotlinGradlePluginApi::class)
val kotlinVersion: String = kotlin.compilerVersion.get()
val composeMultiplatformVersion = "1.13.0"
val testBalloonVersion = "1.2.1"
val androidxTestVersion = "1.7.0"
val junit4Version = "4.13.2"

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

        // WORKAROUND: ...CopyResourcesToAndroidAssetsTask' property 'outputDirectory' doesn't have a configured value
        //     See https://youtrack.jetbrains.com/issue/CMP-9547
        androidResources.enable = true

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

    js {
        browser()
        binaries.executable()
    }

    wasmJs {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyHierarchyTemplate(KotlinHierarchyTemplate.default) {
        group("common") {
            group("jvmAndAndroid") {
                withJvm()
                withAndroidTarget()
            }
        }
    }

    sourceSets {
        commonTest {
            dependencies {
                implementation("de.infix.testBalloon:testBalloon-framework-core:$testBalloonVersion")
                implementation("org.jetbrains.compose.ui:ui-test:$composeMultiplatformVersion")
                implementation("org.jetbrains.compose.material3:material3:$composeMultiplatformVersion")
            }
        }

        named("androidDeviceTest") {
            dependsOn(named("jvmAndAndroidTest").get())
            dependencies {
                implementation("androidx.test:runner:$androidxTestVersion")
                implementation("androidx.compose.ui:ui-test-manifest:$composeMultiplatformVersion")
            }
        }
    }
}
