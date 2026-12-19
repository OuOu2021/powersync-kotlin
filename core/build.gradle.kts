import com.powersync.plugins.utils.powersyncTargets
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

// SPIKE: 精简插件；移除 dokka / kotlinter / mokkery / sonatype 等与发布无关插件。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.mavenPublishPlugin)
    id("com.powersync.plugins.sharedbuild")
}

group = "com.powersync"
version = "1.16.3"

kotlin {
    powersyncTargets(
        android = {
            namespace = "com.powersync.core"

            optimization {
                consumerKeepRules.apply {
                    publish = true
                    file("proguard-rules.pro")
                }
            }
        },
        web = false
    )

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
            }
        }

        val commonNonWeb = create("commonNonWeb") {
            dependsOn(commonMain.get())
        }

        commonMain.configure {
            dependencies {
                api(projects.common)
            }
        }

        androidMain {
            dependsOn(commonNonWeb)

            dependencies {
                api(libs.androidx.sqlite.bundled)
                implementation(libs.ktor.client.okhttp)
            }
        }

        jvmMain {
            dependsOn(commonNonWeb)

            dependencies {
                api(libs.androidx.sqlite.bundled)
                implementation(libs.ktor.client.okhttp)
            }
        }

        nativeMain {
            dependsOn(commonNonWeb)
        }

        // SPIKE: 鸿蒙端使用鸿蒙适配版 androidx sqlite-bundled（含 ohosArm64 SQLite 二进制），
        // 核心扩展通过 libpowersync.so 动态加载（见 DatabaseDriverFactory.ohos.kt）。
        val ohosArm64Main by getting {
            dependencies {
                api(libs.androidx.sqlite.bundled)
            }
        }

        appleMain.dependencies {
            implementation(libs.ktor.client.darwin)

            // We're not using the bundled SQLite library for Apple platforms. Instead, we depend on
            // static-sqlite-driver to link SQLite and have our own bindings implementing the
            // driver.
            implementation(projects.staticSqliteDriver)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
