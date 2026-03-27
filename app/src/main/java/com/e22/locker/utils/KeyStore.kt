package com.e22.locker.utils

import android.util.Base64
import java.security.KeyStore
import java.security.PrivateKey
import java.security.Signature

class KeyStoreUtil {

    // Función para firmar un texto con la clave privada almacenada en el Keystore
    fun signData(data: String): String {
        // Inicializa el Keystore
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        // Obtén la clave privada del Keystore
        val privateKey = keyStore.getKey("myapp-key", null) as PrivateKey

        // Firma los datos usando la clave privada
        val signature = Signature.getInstance("SHA256withRSA")
        signature.initSign(privateKey)
        signature.update(data.toByteArray())

        // Firma y obtiene los datos firmados
        val signedData: ByteArray = signature.sign()

        // Convertir la firma a Base64 para que sea más fácil de enviar
        return Base64.encodeToString(signedData, Base64.DEFAULT)
    }
}