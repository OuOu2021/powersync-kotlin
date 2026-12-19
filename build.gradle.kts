plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.multiplatform.library) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.downloadPlugin) apply false
}

// SPIKE: rsocket-kotlin 无 ohos 变体，全局替换为本构建内的最小桩模块。
allprojects {
    configurations.all {
        resolutionStrategy.dependencySubstitution {
            substitute(module("io.rsocket.kotlin:rsocket-core")).using(project(":spike-stubs:rsocket"))
            substitute(module("io.rsocket.kotlin:rsocket-transport-ktor-websocket-internal")).using(project(":spike-stubs:rsocket"))
        }
    }
}
