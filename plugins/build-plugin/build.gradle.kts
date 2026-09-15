plugins {
    `kotlin-dsl` // Enables Kotlin DSL for writing Gradle build logic
}

gradlePlugin {
    // Define the plugin
    val sharedBuild by plugins.creating {
        id = "com.powersync.plugins.sharedbuild"
        implementationClass = "com.powersync.plugins.sharedbuild.SharedBuildPlugin"
    }

    val utilsCarrier by plugins.creating {
        id = "com.powersync.plugins.utilscarrier"
        implementationClass = "com.powersync.plugins.utilscarrier.UtilsCarrierPlugin"
    }
}

dependencies {
    implementation(libs.gradle.download.task)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.dokka.gradle.plugin)
}
