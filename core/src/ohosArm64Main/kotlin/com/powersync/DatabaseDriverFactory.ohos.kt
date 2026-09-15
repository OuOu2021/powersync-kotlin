/*
 * Copyright (C) 2026 Huawei Device Co., Ltd.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.powersync

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

// 实现思路参考 jvmMain（DatabaseDriverFactory.jvm.kt）：使用 androidx sqlite-bundled
// （鸿蒙适配版 2.7.0-alpha01-0.3.0 已自带 ohosArm64 的 SQLite 二进制）。
@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
public actual class DatabaseDriverFactory :
    DriverBasedInMemoryFactory<BundledSQLiteDriver>(newDriver()),
    PersistentConnectionFactory {
    actual override fun resolveDefaultDatabasePath(dbFilename: String): String = dbFilename

    actual override fun openConnection(
        path: String,
        openFlags: Int,
    ): SQLiteConnection = driver.open(path, openFlags)
}

private fun newDriver() = BundledSQLiteDriver().also { it.addPowerSyncExtension() }

// 与 Android 端一致：按名称加载 PowerSync 核心扩展。
// 前提（已满足，见 spike/REPORT.md「powersync-sqlite-core 鸿蒙交叉编译」）：
// powersync-sqlite-core v0.4.9 已交叉编译出 ohos arm64 的 libpowersync.so，
// 置于 harmonyApp/entry/libs/arm64-v8a/ 并随 hap 打包。
@OptIn(ExperimentalPowerSyncAPI::class)
public fun BundledSQLiteDriver.addPowerSyncExtension() {
    addExtension(resolvePowerSyncLoadableExtensionPath()!!, "sqlite3_powersync_init")
}

internal actual val inMemoryDriver: InMemoryConnectionFactory = DriverBasedInMemoryFactory(newDriver())
