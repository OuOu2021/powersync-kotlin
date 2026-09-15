package com.powersync.plugins.utilscarrier

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * SPIKE: 空插件，仅用于把 build-plugin 的 jar（含 com.powersync.compile.* 与
 * com.powersync.plugins.utils.* 工具类）挂到应用它的模块的构建脚本类路径上。
 */
class UtilsCarrierPlugin : Plugin<Project> {
    override fun apply(project: Project) {}
}
