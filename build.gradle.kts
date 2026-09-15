plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.downloadPlugin) apply false
}

// SPIKE: skie configuration-annotations / rsocket-kotlin 无鸿蒙适配版，
// 全局替换为本构建内的最小桩模块（spike-stubs/）。stately 已用鸿蒙版 2.1.0-1.0.0。
allprojects {
    configurations.all {
        resolutionStrategy.dependencySubstitution {
            substitute(module("co.touchlab.skie:configuration-annotations")).using(project(":spike-stubs:skie-annotations"))
            substitute(module("io.rsocket.kotlin:rsocket-core")).using(project(":spike-stubs:rsocket"))
            substitute(module("io.rsocket.kotlin:rsocket-transport-ktor-websocket-internal")).using(project(":spike-stubs:rsocket"))
        }
    }
}
