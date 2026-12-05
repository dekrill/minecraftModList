package omstu.pin252t.ryazanov.domain

class ModRequestException(
    val error: ModError,
    cause: Throwable? = null
) : Exception(error.toString(), cause)

fun Throwable.toModError(): ModError = when (this) {
    is ModRequestException -> error
    else -> ModError.Unexpected
}
