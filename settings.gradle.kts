pluginManagement {
    repositories {
        // 鸿蒙定制 KMP 工具链与 CPF-KMP-CMP 适配库所在的私有 Nexus
        maven("https://maven.eazytec-cloud.com/nexus/repository/maven-hw/")
        maven("https://maven.eazytec-cloud.com/nexus/repository/maven-public/")
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
    includeBuild("plugins")
}

dependencyResolutionManagement {
    repositories {
        maven("https://maven.eazytec-cloud.com/nexus/repository/maven-hw/")
        maven("https://maven.eazytec-cloud.com/nexus/repository/maven-public/")
        google()
        mavenCentral()
    }
}

rootProject.name = "powersync-root"

// SPIKE: 只保留鸿蒙/Android/iOS 发布所需模块；demos、compose、integrations、
// 测试模块等全部移除。
include(":internal:download-core-extension")
include(":internal:prebuild-binaries")

include(":common")
include(":core")
include(":static-sqlite-driver")

// SPIKE: rsocket-kotlin 无鸿蒙适配版，最小桩替代
include(":spike-stubs:rsocket")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
