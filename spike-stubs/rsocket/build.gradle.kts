plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.mavenPublishPlugin)
}

group = "com.powersync"
version = "1.16.3"

// SPIKE: io.rsocket.kotlin:rsocket-core 与 rsocket-transport-ktor-websocket-internal
// 无鸿蒙适配版。这里提供 :common 的 RSocketSupport.nonWeb.kt 用到的最小 API 面。
// 注意：这些桩仅保证可编译，connect() 会抛 NotImplementedError。
kotlin {
    jvm()
    iosArm64()
    iosSimulatorArm64()
    ohosArm64()

    android {
        namespace = "com.powersync.spikestub.rsocket"
        compileSdk = 37
        minSdk = 24
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io)
        }
    }
}
