package omstu.pin252t.ryazanov.domain

sealed interface ModError {
    data object Network : ModError
    data object NotFound : ModError
    data class Server(val status: Int) : ModError
    data object Unexpected : ModError
}
