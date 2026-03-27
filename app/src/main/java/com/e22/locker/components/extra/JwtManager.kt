package com.e22.locker.components.extra

import com.e22.locker.data.models.jwt.JwtData
import com.google.gson.Gson
import java.util.Base64

object JwtManager {

    private fun decodeJWTBody(token: String): String {
        val parts = token.split(".")
        if (parts.size != 3) {
            throw IllegalArgumentException("JWT no tiene 3 partes")
        }

        return String(Base64.getUrlDecoder().decode(parts[1]))
    }

    fun getDataFromJwt(encodedJwt: String): JwtData {
        val decodedBody = decodeJWTBody(encodedJwt)
        return Gson().fromJson(decodedBody, JwtData::class.java)
    }
}