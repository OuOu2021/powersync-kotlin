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

// 语义与 Android 端一致（ConnectionFactory.android.kt 返回 "libpowersync.so"）：
// 由 SQLite 在运行时按名称 dlopen 加载 PowerSync 核心扩展。
// 注意：powersync-sqlite-core（Rust）尚未交叉编译到 aarch64-linux-ohos，
// 需要应用侧将 ohos 版 libpowersync.so 打包进鸿蒙应用的 Native 库目录后才能实际加载。
@Throws(PowerSyncException::class)
public actual fun resolvePowerSyncLoadableExtensionPath(): String? = "libpowersync.so"
