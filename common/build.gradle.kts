import com.powersync.plugins.utils.powersyncTargets
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.Family
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

// SPIKE: 移除 mavenPublishPlugin / downloadPlugin / kotlinter / sonatype / sharedbuild /
// mokkery / atomicfu 插件 / dokka-convention 等与编译无关的插件；
// atomicfu 改为直接依赖库（鸿蒙版 atomicfu gradle 插件 marker 未验证）。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.android.library)
    alias(libs.plugins.mavenPublishPlugin)
    id("com.powersync.plugins.sharedbuild")
}

// SPIKE: 原构建由 sonatype 插件设置 group/version，移除后在此显式设置
group = "com.powersync"
version = "1.9.0"

val generateVersionConstant by tasks.registering {
    val target = project.layout.buildDirectory.dir("generated/constants")
    val packageName = "com.powersync.build"

    outputs.dir(target)
    val currentVersion = version.toString()

    doLast {
        val dir = target.get().asFile
        dir.mkdir()
        val rootPath = dir.toPath()

        val source =
            """
            package $packageName

            internal const val LIBRARY_VERSION: String = "$currentVersion"

            """.trimIndent()

        val packageRoot = packageName.split('.').fold(rootPath, Path::resolve)
        packageRoot.createDirectories()

        packageRoot.resolve("BuildConstants.kt").writeText(source)
    }
}

kotlin {
    powersyncTargets()

    targets.withType<KotlinNativeTarget> {
        compilations.named("main") {
            compileTaskProvider {
                compilerOptions.freeCompilerArgs.add("-Xexport-kdoc")
            }

            if (target.konanTarget.family == Family.WATCHOS) {
                // We're linking the core extension statically, which means that we need a cinterop
                // to call powersync_init_static
                cinterops.create("powersync_static") {
                    packageName("com.powersync.static")
                    headers(file("src/watchosMain/powersync_static.h"))
                }
            }

            cinterops.create("sqlite3") {
                // We're not linking SQLite here (to allow using this package with e.g. SQLCipher or
                // SQLite3MultipleCiphers), :core depends on this package and is responsible for bundling SQLite.
                packageName("com.powersync.internal.sqlite3")
                includeDirs.allHeaders("src/nativeMain/interop/")
                definitionFile.set(project.file("src/nativeMain/interop/sqlite3.def"))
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
                optIn("com.powersync.PowerSyncInternal")
            }
        }

        val commonJava by creating {
            dependsOn(commonMain.get())
        }

        commonMain.configure {
            kotlin {
                srcDir(generateVersionConstant)
            }

            dependencies {
                api(libs.androidx.sqlite.sqlite)

                implementation(libs.uuid)
                implementation(libs.kotlin.stdlib)
                implementation(libs.ktor.client.contentnegotiation)
                implementation(libs.ktor.serialization.json)
                implementation(libs.kotlinx.io)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.datetime)
                implementation(libs.stately.concurrency)
                implementation(libs.configuration.annotations)
                implementation(libs.rsocket.core)
                implementation(libs.rsocket.transport.websocket)
                implementation(libs.atomicfu.lib)
                api(libs.ktor.client.core)
                api(libs.kermit)
            }
        }

        androidMain {
            dependsOn(commonJava)
            dependencies {
                api(libs.powersync.sqlite.core.android)
            }
        }

        jvmMain {
            dependsOn(commonJava)
        }

        // Common apple targets where we link the core extension dynamically
        val appleNonWatchOsMain by creating {
            dependsOn(appleMain.get())
        }

        macosMain.orNull?.dependsOn(appleNonWatchOsMain)
        iosMain.orNull?.dependsOn(appleNonWatchOsMain)
        tvosMain.orNull?.dependsOn(appleNonWatchOsMain)

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        // SPIKE: 移除 jvmTest/appleTest 对 commonIntegrationTest 的接线（依赖 :internal:testutils）
    }
}

android {
    compileOptions {
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            buildConfigField("boolean", "DEBUG", "false")
        }
        debug {
            buildConfigField("boolean", "DEBUG", "true")
        }
    }

    namespace = "com.powersync.common"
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
