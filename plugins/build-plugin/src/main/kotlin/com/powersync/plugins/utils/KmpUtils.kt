package com.powersync.plugins.utils

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinTargetContainerWithPresetFunctions

public fun KotlinTargetContainerWithPresetFunctions.powersyncTargets(
    native: Boolean = true,
    jvm: Boolean = true,
    android: Boolean = true,
    // SPIKE: 鸿蒙目标开关；static-sqlite-driver 暂无 ohos 预编译 sqlite3.a，传 ohos=false
    ohos: Boolean = true,
    // SPIKE: 默认关闭 macos/tvos/watchos，缩短 spike 迭代时的配置与平台库生成时间
    includeTargetsWithoutComposeSupport: Boolean = false,
    watchOS: Boolean = true,
    legacyJavaSupport: Boolean = true,
) {
    if (jvm) {
        if (android) {
            androidTarget {
                publishLibraryVariants("release", "debug")

                @OptIn(ExperimentalKotlinGradlePluginApi::class)
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
        }

        jvm {
            @OptIn(ExperimentalKotlinGradlePluginApi::class)
            compilerOptions {
                if (legacyJavaSupport) {
                    jvmTarget.set(JvmTarget.JVM_1_8)
                    // https://jakewharton.com/kotlins-jdk-release-compatibility-flag/
                    freeCompilerArgs.add("-Xjdk-release=8")
                } else {
                    jvmTarget.set(JvmTarget.JVM_11)
                    freeCompilerArgs.add("-Xjdk-release=11")
                }
            }
        }
    }

    if (native) {
        // SPIKE: 去掉 iosX64（CPF 适配版 androidx-sqlite 2.7.0-alpha01-0.3.0 不提供 iosX64 变体）
        iosArm64()
        iosSimulatorArm64()

        // SPIKE: 鸿蒙目标（Kotlin/Native OHOS fork）
        if (ohos) {
            ohosArm64()
            // ohosX64()  // 规则3：ktor/kermit/uuid/androidx-sqlite/stately 的鸿蒙版均无 ohos_x64 variant，暂注释
        }

        if (includeTargetsWithoutComposeSupport) {
            macosX64()
            macosArm64()

            tvosSimulatorArm64()
            tvosX64()
            tvosArm64()

            if (watchOS) {
                watchosDeviceArm64() // aarch64-apple-watchos
                watchosArm64() // arm64_32-apple-watchos

                watchosSimulatorArm64() // aarch64-apple-watchos-simulator
                watchosX64() // x86_64-apple-watchos-simulator
            }
        }
    }
}
