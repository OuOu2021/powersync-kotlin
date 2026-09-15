plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.mavenPublishPlugin)
}

group = "com.powersync.spike"
version = "1.9.0"

// SPIKE: co.touchlab.skie:configuration-annotations 无鸿蒙适配版。
// 这些注解仅用于 SKIE 的 Swift 互操作配置，在 ohos 上是无操作标记，桩为纯注解声明。
kotlin {
    jvm()
    androidTarget()
    iosArm64()
    iosSimulatorArm64()
    ohosArm64()
}

android {
    namespace = "com.powersync.spikestub.skieannotations"
    compileSdk = 36
}
