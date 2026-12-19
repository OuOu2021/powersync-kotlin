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

package io.rsocket.kotlin.core

import io.rsocket.kotlin.keepalive.KeepAlive
import io.rsocket.kotlin.payload.Payload
import io.rsocket.kotlin.payload.PayloadMimeType
import io.rsocket.kotlin.transport.RSocketClientTarget
import kotlinx.coroutines.flow.Flow

// SPIKE STUB: io.rsocket.kotlin.core 的最小 API 面，仅供 ohos 试编译。
// connect() 直接抛异常 —— 真实移植需要 rsocket-kotlin 提供 ohos 变体。

public sealed class RSocketError(
    message: String? = null,
    cause: Throwable? = null,
) : RuntimeException(message, cause) {
    public open class Setup(
        message: String? = null,
        cause: Throwable? = null,
    ) : RSocketError(message, cause) {
        public class Rejected(
            message: String? = null,
            cause: Throwable? = null,
        ) : Setup(message, cause)
    }
}

public interface RSocket {
    public fun requestStream(payload: Payload): Flow<Payload>
}

public class RSocketConnector private constructor() {
    public suspend fun connect(target: RSocketClientTarget): RSocket =
        throw NotImplementedError("rsocket-kotlin 尚无 ohos 变体（spike 桩）")

    public companion object {
        public operator fun invoke(config: Config.() -> Unit): RSocketConnector = RSocketConnector()
    }
}

public class Config {
    public fun connectionConfig(block: ConnectionConfig.() -> Unit) {}
}

public class ConnectionConfig {
    public var payloadMimeType: PayloadMimeType? = null
    public var keepAlive: KeepAlive? = null

    public fun setupPayload(block: () -> Payload) {}
}