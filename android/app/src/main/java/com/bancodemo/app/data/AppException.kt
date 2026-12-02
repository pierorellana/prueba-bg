package com.bancodemo.app.data

import com.bancodemo.app.data.remote.ApiErrorDto
import com.bancodemo.app.data.remote.NetworkModule
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.time.DateTimeException

/** Errores de datos ya normalizados para la capa de UI. */
sealed class AppException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Unauthorized(cause: Throwable? = null) : AppException("No autorizado", cause)
    class NotFound(val serverMessage: String?, cause: Throwable? = null) : AppException("No encontrado", cause)
    class Conflict(val code: String?, val serverMessage: String?, cause: Throwable? = null) :
        AppException("Conflicto", cause)
    class Validation(val serverMessage: String?, cause: Throwable? = null) : AppException("Solicitud inválida", cause)
    class Server(val statusCode: Int, cause: Throwable? = null) : AppException("Error del servidor $statusCode", cause)
    class Network(cause: Throwable? = null) : AppException("Error de red", cause)
    class Unexpected(cause: Throwable? = null) : AppException("Error inesperado", cause)
}

fun AppException.userMessage(): String = when (this) {
    is AppException.Unauthorized -> "Tu sesión de demostración no está autorizada (401). Intenta nuevamente más tarde."
    is AppException.NotFound -> serverMessage ?: "El recurso solicitado no existe."
    is AppException.Conflict -> serverMessage ?: "La operación entra en conflicto con el estado actual."
    is AppException.Validation -> serverMessage ?: "Los datos enviados no son válidos."
    is AppException.Server -> "El servidor no pudo responder (código $statusCode). Intenta nuevamente."
    is AppException.Network -> "No se pudo conectar con el servidor. Verifica que el backend esté en ejecución."
    is AppException.Unexpected -> "Ocurrió un error inesperado."
}

internal fun HttpException.toAppException(): AppException {
    val error = parseErrorBody()
    return when (val status = code()) {
        401 -> AppException.Unauthorized(this)
        404 -> AppException.NotFound(error?.message, this)
        409 -> AppException.Conflict(error?.code, error?.message, this)
        400 -> AppException.Validation(error?.message, this)
        in 500..599 -> AppException.Server(status, this)
        else -> AppException.Unexpected(this)
    }
}

private fun HttpException.parseErrorBody(): ApiErrorDto? = try {
    response()?.errorBody()?.string()?.let { NetworkModule.json.decodeFromString(ApiErrorDto.serializer(), it) }
} catch (e: SerializationException) {
    null
} catch (e: IllegalArgumentException) {
    null
} catch (e: IOException) {
    null
}

/** Ejecuta una llamada remota y traduce los errores a [AppException]. */
internal suspend fun <T> apiCall(block: suspend () -> T): T = try {
    block()
} catch (e: HttpException) {
    throw e.toAppException()
} catch (e: IOException) {
    throw AppException.Network(e)
} catch (e: SerializationException) {
    throw AppException.Unexpected(e)
} catch (e: IllegalArgumentException) {
    throw AppException.Unexpected(e)
} catch (e: DateTimeException) {
    // Fecha mal formada en la respuesta (Instant.parse): no debe tumbar la app.
    throw AppException.Unexpected(e)
}
