package com.ucenm.incidencias_app_examen_ll.network

import retrofit2.Response
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class ValidationError(val message: String) : ApiResult<Nothing>()
    data object SessionExpired : ApiResult<Nothing>()
    data class NetworkError(val message: String) : ApiResult<Nothing>()
    data class HttpError(val code: Int, val message: String) : ApiResult<Nothing>()
}

suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        when {
            response.isSuccessful -> {
                val body = response.body()
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(body as T)
            }
            response.code() == 401 -> ApiResult.SessionExpired
            response.code() == 400 -> {
                val errText = response.errorBody()?.string().orEmpty()
                ApiResult.ValidationError(errText.ifBlank { "Datos invalidos (400)." })
            }
            response.code() == 404 -> ApiResult.HttpError(404, "Recurso no encontrado (404).")
            else -> ApiResult.HttpError(response.code(), "Error HTTP ${response.code()}.")
        }
    } catch (_: IOException) {
        ApiResult.NetworkError("No se pudo conectar al servidor en el puerto 5080. Asegúrate de que la API esté encendida y ejecutándose.")
    } catch (e: Exception) {
        ApiResult.NetworkError("Error inesperado: ${e.localizedMessage ?: "desconocido"}")
    }
}
