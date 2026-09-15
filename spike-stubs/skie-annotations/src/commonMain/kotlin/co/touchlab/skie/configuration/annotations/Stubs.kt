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

package co.touchlab.skie.configuration.annotations

// SPIKE STUB: SKIE 配置注解，仅 Swift 导出工具链读取；ohos 上为无操作标记。

public annotation class DefaultArgumentInterop {
    public annotation class Enabled
}

public annotation class FunctionInterop {
    public annotation class FileScopeConversion {
        public annotation class Disabled
    }
}