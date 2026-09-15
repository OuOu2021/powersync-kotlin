pluginManagement {
    repositories {
        // 鸿蒙定制 KMP 工具链与 CPF-KMP-CMP 适配库所在的私有 Nexus（OHOS 仓库放最前）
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
        maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    }
}

rootProject.name = "powersync-root"

// SPIKE: 只保留试编 :common / :core 所需的模块；demos、compose、integrations、
// :internal:testutils（mokkery 插件无 ohos 支持）等全部移除。
include(":internal:download-core-extension")
include(":internal:prebuild-binaries")

include(":common")
include(":core")
include(":static-sqlite-driver")

// SPIKE: 无鸿蒙适配版依赖的最小桩模块
// （stately-concurrency 已有官方鸿蒙版 2.1.0-1.0.0，无需桩）
include(":spike-stubs:skie-annotations")
include(":spike-stubs:rsocket")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
