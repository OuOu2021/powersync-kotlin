plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.mavenPublishPlugin)
}

group = "com.powersync.spike"
version = "1.9.0"

// SPIKE: io.rsocket.kotlin:rsocket-core 与 rsocket-transport-ktor-websocket-internal
// 无鸿蒙适配版。这里提供 :common 的 RSocketSupport.kt 用到的最小 API 面。
// 注意：这些桩仅保证可编译，connect() 会抛 NotImplementedError ——
// 真实移植需要 rsocket-kotlin 增加 ohos 目标（见报告）。
kotlin {
    jvm()
    androidTarget()
    iosArm64()
    iosSimulatorArm64()
    ohosArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io)
        }
    }
}

android {
    namespace = "com.powersync.spikestub.rsocket"
    compileSdk = 36
}
