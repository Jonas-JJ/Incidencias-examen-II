package com.ucenm.incidencias_app_examen_ll.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String?, val expiresAtUtc: String?, val email: String?)

data class IncidenciaDto(
    val id: Int,
    val titulo: String?,
    val descripcion: String?,
    val estado: String?,
    val fechaCreacion: String?
)

data class CreateIncidenciaRequest(
    val titulo: String,
    val descripcion: String,
    val estado: String = "Abierta"
)

data class UpdateIncidenciaRequest(
    val titulo: String,
    val descripcion: String,
    val estado: String
)

data class UpdateEstadoRequest(val estado: String)

interface IncidenciasApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/incidencias")
    suspend fun getIncidencias(): Response<List<IncidenciaDto>>

    @POST("api/incidencias")
    suspend fun createIncidencia(@Body request: CreateIncidenciaRequest): Response<IncidenciaDto>

    @PUT("api/incidencias/{id}")
    suspend fun updateIncidencia(
        @Path("id") id: Int,
        @Body request: UpdateIncidenciaRequest
    ): Response<Unit>

    @PATCH("api/incidencias/{id}/estado")
    suspend fun changeEstado(
        @Path("id") id: Int,
        @Body request: UpdateEstadoRequest
    ): Response<Unit>

    @DELETE("api/incidencias/{id}")
    suspend fun deleteIncidencia(@Path("id") id: Int): Response<Unit>
}

object ApiClient {
    private var tokenProvider: () -> String? = { null }

    fun configureTokenProvider(provider: () -> String?) {
        tokenProvider = provider
    }

    private fun sanitizeUrl(input: String?): String {
        if (input.isNullOrBlank()) return "http://10.0.2.2:5080/"
        var cleaned = input.trim()

        val markdownMatcher = Regex("\\[.*?\\]\\((.*?)\\)").find(cleaned)
        if (markdownMatcher != null) {
            cleaned = markdownMatcher.groupValues[1]
        }

        cleaned = cleaned
            .replace("[", "")
            .replace("]", "")
            .replace("(", "")
            .replace(")", "")
            .replace("\"", "")
            .replace("'", "")
            .trim()

        if (cleaned.contains(" ")) {
            cleaned = cleaned.substringBefore(" ")
        }

        if (cleaned.isBlank()) return "http://10.0.2.2:5080/"

        if (!cleaned.startsWith("http://", ignoreCase = true) && !cleaned.startsWith("https://", ignoreCase = true)) {
            cleaned = "http://$cleaned"
        }

        if (!cleaned.endsWith("/")) {
            cleaned = "$cleaned/"
        }

        return cleaned
    }

    fun create(baseUrl: String): IncidenciasApiService {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = tokenProvider()
            val builder = original.newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val normalizedUrl = sanitizeUrl(baseUrl)

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IncidenciasApiService::class.java)
    }
}
