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

package io.rsocket.kotlin.transport.ktor.websocket.internal

import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.rsocket.kotlin.transport.RSocketConnection

// SPIKE STUB: 仅供 ohos 试编译，不含任何真实传输逻辑。

public class KtorWebSocketConnection(
    public val session: DefaultClientWebSocketSession,
) : RSocketConnection