import com.powersync.compile.CreateSqliteCInterop
import com.powersync.plugins.utils.powersyncTargets
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.konan.target.HostManager

// SPIKE: 精简插件；仅 Apple 目标使用静态 SQLite。
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.mavenPublishPlugin)
    id("com.powersync.plugins.sharedbuild")
}

group = "com.powersync"
version = "1.16.3"

val nativeSqliteConfiguration = configurations.create("nativeSqliteConfiguration") {
    isCanBeConsumed = false
}

dependencies {
    nativeSqliteConfiguration(project(path=":internal:prebuild-binaries", configuration="nativeSqliteConfiguration"))
}

fun linkSqliteCInterop(target: KotlinNativeTarget): TaskProvider<CreateSqliteCInterop> {
    val buildCInteropDef = tasks.register("${target.name}CinteropSqlite", CreateSqliteCInterop::class) {
        val precompiledSqlite: FileCollection = nativeSqliteConfiguration
        inputs.files(precompiledSqlite)
        dependsOn(precompiledSqlite)

        val staticLibrary = precompiledSqlite.singleFile.resolve("${target.konanTarget.name}sqlite3.a")
        archiveFile.set(staticLibrary)
        definitionFile.value(layout.buildDirectory.map { it.file("interopDefs/${target.name}/sqlite3.def") })
    }

    return buildCInteropDef
}

val hostManager = HostManager()

kotlin {
    // SPIKE: 仅在 Apple 原生产物中使用静态 SQLite；ohos 走 androidx sqlite-bundled
    powersyncTargets(jvm=false, ohos=false)

    applyDefaultHierarchyTemplate()
    explicitApi()

    sourceSets {
        all {
            languageSettings.apply {
                optIn("kotlin.experimental.ExperimentalNativeApi")
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlinx.cinterop.BetaInteropApi")
            }
        }
    }

    targets.withType<KotlinNativeTarget> {
        if (hostManager.isEnabled(konanTarget)) {
            val interopSource = linkSqliteCInterop(this)

            compilations.named("main") {
                cinterops.create("sqlite3") {
                    definitionFile.set(interopSource.flatMap { it.definitionFile })
                }
            }
        }
    }
}
