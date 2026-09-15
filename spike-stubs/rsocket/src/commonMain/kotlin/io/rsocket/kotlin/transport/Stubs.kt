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

package io.rsocket.kotlin.transport

import kotlin.coroutines.CoroutineContext

// SPIKE STUB: io.rsocket.kotlin.transport 的最小 API 面，仅供 ohos 试编译。

@RequiresOptIn
public annotation class RSocketTransportApi

public interface RSocketConnection

public interface RSocketClientTarget {
    public suspend fun connectClient(): RSocketConnection

    public val coroutineContext: CoroutineContext
}