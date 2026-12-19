package com.powersync

// 鸿蒙端与 Android 语义一致：SQLite 运行时按名称 dlopen 加载 PowerSync 核心扩展。
// 应用侧需将 ohos 版 libpowersync.so 打包进鸿蒙应用的 Native 库目录，
// 并在调用前按绝对路径预加载（musl 不按裸名称搜索 hap 库目录）。
@Throws(PowerSyncException::class)
public actual fun resolvePowerSyncLoadableExtensionPath(): String? = "libpowersync.so"
