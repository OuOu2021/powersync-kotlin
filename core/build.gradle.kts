import com.powersync.plugins.utils.powersyncTargets
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

// SPIKE: 移除 downloadPlugin / kotlinter / sonatype / mokkery / dokka-convention 等与编译无关的插件。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.mavenPublishPlugin)
    id("com.powersync.plugins.sharedbuild")
}

group = "com.powersync"
version = "1.9.0"

kotlin {
    powersyncTargets()

    targets.withType<KotlinNativeTarget> {
        compilations.named("main") {
            compileTaskProvider {
                compilerOptions.freeCompilerArgs.add("-Xexport-kdoc")
            }
        }
    }

    explicitApi()

    applyDefaultHierarchyTemplate()
    sourceSets {
        all {
            languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlin.time.ExperimentalTime")
                optIn("kotlin.experimental.ExperimentalObjCRefinement")
            }
        }

        commonMain.configure {
            dependencies {
                api(projects.common)
            }
        }

        androidMain {
            dependencies {
                api(libs.powersync.sqlite.core.android)
                api(libs.androidx.sqlite.bundled)
                implementation(libs.ktor.client.okhttp)
            }
        }

        jvmMain {
            dependencies {
                api(libs.androidx.sqlite.bundled)
                implementation(libs.ktor.client.okhttp)
            }
        }

        appleMain.dependencies {
            implementation(libs.ktor.client.darwin)

            // We're not using the bundled SQLite library for Apple platforms. Instead, we depend on
            // static-sqlite-driver to link SQLite and have our own bindings implementing the
            // driver. The reason for this is that androidx.sqlite-bundled causes linker errors for
            // our Swift SDK.
            implementation(projects.staticSqliteDriver)
        }

        // SPIKE: ohos 使用鸿蒙适配版 androidx sqlite-bundled（含 ohosArm64 SQLite 二进制）
        ohosArm64Main.dependencies {
            api(libs.androidx.sqlite.bundled)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    compileOptions {
        targetCompatibility = JavaVersion.VERSION_17
    }

    namespace = "com.powersync.core"
    compileSdk =
        libs.versions.android.compileSdk
            .get()
            .toInt()
    defaultConfig {
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        consumerProguardFiles("proguard-rules.pro")
    }
}
