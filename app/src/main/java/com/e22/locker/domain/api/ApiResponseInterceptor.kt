package com.e22.locker.domain.api

import android.content.Context
import com.e22.locker.R
import com.e22.locker.domain.usecase.token.TokenRefreshUseCaseImpl
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import javax.inject.Inject
import javax.inject.Provider

class ApiResponseInterceptor @Inject constructor(
    private val context: Context,
    private val tokenRefreshUseCaseProvider: Provider<TokenRefreshUseCaseImpl>
) : Interceptor {


    // @Inject
    //lateinit var tokenRefreshViewModel : TokenRefreshViewModel

    override fun intercept(chain: Interceptor.Chain): Response {


        val response = try {
            chain.proceed(chain.request())
        } catch (e: IOException) {
            // Maneja errores de red como falta de conexión a Internet
            return createErrorResponse(chain, 2, context.getString(R.string.verifica_internet))
        }

        try {
            // Inspecciona el código de estado HTTP
            return when (response.code) {
                in 200..299 -> {
                    // Respuesta exitosa, retorna sin modificaciones
                    return response
                }

                in 400..599 -> {

                    when (response.code) {
                        401 -> {


                            if (!response.request.url.toString()
                                    .contains("refresh-token") && !response.request.url.toString()
                                    .contains("/api/apk-versions/update-device-status-android")
                            ) {
                                // Manejar el error 401 (No autorizado)
                                synchronized(this) { // Sincronización para evitar llamadas múltiples simultáneamente
                                    val newToken = runBlocking {

                                        try {
                                            val result = tokenRefreshUseCaseProvider.get().runInt()
                                            result

                                        } catch (ex: Exception) {
                                            ex.printStackTrace()
                                            ""
                                        }
                                    }
                                    if (newToken != null) {
                                        // Actualizar la solicitud original con el nuevo token
                                        val newRequest = chain.request().newBuilder()
                                            .header("Authorization", "Bearer $newToken")
                                            .build()
                                        return chain.proceed(newRequest) // Intenta de nuevo con el nuevo token
                                    } else {
                                        // Si no se pudo refrescar el token, retorna un error
                                        return createErrorResponse(
                                            chain,
                                            401,
                                            "Error de acceso de usuario"
                                        )
                                    }
                                }
                            }

                            val errorBody = response.peekBody(Long.MAX_VALUE).string()
                            createErrorResponse(chain, response.code, getErrorMessage(errorBody))

                        }

                        else -> {
                            // Error del servidor (5xx)
                            val errorBody = response.peekBody(Long.MAX_VALUE).string()
                            createErrorResponse(chain, response.code, getErrorMessage(errorBody))
                        }
                    }

                }

                else -> {
                    // Otros errores
                    createErrorResponse(chain, 1, context.getString(R.string.error_unexpected))
                }
            }
        } catch (e: Exception) {
            println("Except getting codes $e")
            return createErrorResponse(chain, 1, context.getString(R.string.error_unexpected))
        }
    }


    private fun getErrorMessage(errorMessage: String): String {
        val errorModel = Gson().fromJson(errorMessage, JsonObject::class.java)
        val messageAsString = errorModel.get("message").asString
        return messageAsString
    }

    private fun createErrorResponse(
        chain: Interceptor.Chain,
        code: Int,
        message: String
    ): Response {
        return Response.Builder()
            .request(chain.request())
            .protocol(chain.connection()?.protocol() ?: okhttp3.Protocol.HTTP_1_1)
            .code(code) // Código personalizado
            .message(message)
            .body(message.toResponseBody(null)) // Mensaje como cuerpo
            .build()
    }
}
