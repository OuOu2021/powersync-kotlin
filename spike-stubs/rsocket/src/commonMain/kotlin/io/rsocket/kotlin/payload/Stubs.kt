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

package io.rsocket.kotlin.payload

import kotlinx.io.Buffer

// SPIKE STUB: io.rsocket.kotlin.payload 的最小 API 面，仅供 ohos 试编译。

public class Payload(
    public val data: Buffer,
    public val metadata: Buffer?,
)

public class PayloadMimeType(
    public val metadata: String,
    public val data: String,
)

public class PayloadBuilder {
    internal val dataBuffer = Buffer()
    internal var metadataBuffer: Buffer? = null

    internal fun build(): Payload = Payload(dataBuffer, metadataBuffer)
}

public fun PayloadBuilder.data(value: String) {
    dataBuffer.write(value.encodeToByteArray())
}

public fun PayloadBuilder.metadata(value: String) {
    metadataBuffer = Buffer().apply { write(value.encodeToByteArray()) }
}

public fun buildPayload(block: PayloadBuilder.() -> Unit): Payload = PayloadBuilder().apply(block).build()