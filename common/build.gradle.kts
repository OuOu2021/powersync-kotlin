import com.powersync.compile.CreatePowerSyncSqliteCoreCInterop
import com.powersync.plugins.utils.powersyncTargets
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.KonanTarget
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeText

// SPIKE: 精简插件；移除 dokka / kotlinter / mokkery / sonatype 等与发布无关插件。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.mavenPublishPlugin)
    alias(libs.plugins.downloadPlugin)
    id("com.powersync.plugins.sharedbuild")
}

group = "com.powersync"
version = "1.16.3"

val powersyncStaticLibrariesConfiguration = configurations.create("powersyncStaticLibrariesConfiguration") {
    isCanBeConsumed = false
}

dependencies {
    powersyncStaticLibrariesConfiguration(project(path=":internal:download-core-extension", configuration="powersyncStaticLibrariesConfiguration"))
}

fun linkCoreExtensionStatically(target: KotlinNativeTarget): TaskProvider<CreatePowerSyncSqliteCoreCInterop> {
    val buildCInteropDef = tasks.register("${target.name}CinteropCoreExtension", CreatePowerSyncSqliteCoreCInterop::class) {
        val precompiledSqlite: FileCollection = powersyncStaticLibrariesConfiguration
        inputs.files(precompiledSqlite)
        dependsOn(precompiledSqlite)

        val fileName = when (val konanTarget = target.konanTarget) {
            KonanTarget.LINUX_ARM64 -> "libpowersync_aarch64.linux.a"
            KonanTarget.LINUX_X64 -> "libpowersync_x64.linux.a"
            KonanTarget.MINGW_X64 -> "powersync_x64.lib"
            KonanTarget.MACOS_ARM64 -> "libpowersync_aarch64.macos.a"
            KonanTarget.MACOS_X64 -> "libpowersync_x64.macos.a"
            KonanTarget.IOS_ARM64 -> "libpowersync_aarch64.ios.a"
            KonanTarget.IOS_SIMULATOR_ARM64 -> "libpowersync_aarch64.ios-sim.a"
            KonanTarget.IOS_X64 -> "libpowersync_x64.ios-sim.a"
            KonanTarget.TVOS_ARM64 -> "libpowersync_aarch64.tvos.a"
            KonanTarget.TVOS_SIMULATOR_ARM64 -> "libpowersync_aarch64.tvos-sim.a"
            KonanTarget.TVOS_X64 -> "libpowersync_x64.tvos-sim.a"
            KonanTarget.WATCHOS_ARM64 -> "libpowersync_arm64_32.watchos.a"
            KonanTarget.WATCHOS_DEVICE_ARM64 -> "libpowersync_aarch64.watchos.a"
            KonanTarget.WATCHOS_SIMULATOR_ARM64 -> "libpowersync_aarch64.watchos-sim.a"
            KonanTarget.WATCHOS_X64 -> "libpowersync_x64.watchos-sim.a"
            else -> error("Unsupported target: $konanTarget")
        }

        val staticLibrary = precompiledSqlite.singleFile.resolve(fileName)
        archiveFile.set(staticLibrary)
        definitionFile.value(layout.buildDirectory.map { it.file("interopDefs/${target.name}/sqlite3mc.def") })
    }

    return buildCInteropDef
}

val generateVersionConstant = tasks.register("generateVersionConstant") {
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
    powersyncTargets(
        android = {
            namespace = "com.powersync.common"
        },
        web = false
    )

    targets.withType<KotlinNativeTarget> {
        // SPIKE: 仅 Apple 目标静态链接 PowerSync 核心扩展；ohos 使用动态加载 libpowersync.so
        if (konanTarget.name.startsWith("ios")) {
            compilations.named("main") {
                compileTaskProvider {
                    compilerOptions.freeCompilerArgs.add("-Xexport-kdoc")
                }

                cinterops.create("core_extension") {
                    val interopSource = linkCoreExtensionStatically(this@withType)
                    definitionFile.set(interopSource.flatMap { it.definitionFile })
                }

                cinterops.create("sqlite3") {
                    packageName("com.powersync.internal.sqlite3")
                    includeDirs.allHeaders("src/nativeMain/interop/")
                    definitionFile.set(project.file("src/nativeMain/interop/sqlite3.def"))
                }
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
                optIn("com.powersync.PowerSyncInternal")
            }
        }

        val commonNonWeb = create("commonNonWeb") {
            dependsOn(commonMain.get())

            dependencies {
                implementation(libs.rsocket.core)
                implementation(libs.rsocket.transport.websocket)
            }
        }

        val commonJava = create("commonJava") {
            dependsOn(commonNonWeb)
        }

        commonMain.configure {
            kotlin {
                srcDir(generateVersionConstant)
            }

            dependencies {
                api(libs.androidx.sqlite.sqlite)
                implementation(libs.androidx.sqlite.async)

                implementation(libs.kotlin.stdlib)
                implementation(libs.ktor.client.contentnegotiation)
                implementation(libs.ktor.serialization.json)
                implementation(libs.kotlinx.io)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.datetime)
                implementation(libs.stately.concurrency)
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

        nativeMain {
            dependsOn(commonNonWeb)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
