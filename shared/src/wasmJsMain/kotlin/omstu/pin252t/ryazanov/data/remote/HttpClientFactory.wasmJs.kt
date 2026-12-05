package omstu.pin252t.ryazanov.data.remote

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.js.Js

internal actual fun platformHttpEngine(): HttpClientEngine = Js.create()
