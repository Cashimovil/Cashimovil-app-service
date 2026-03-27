package com.e22.locker.data.models.auth

object LoginValidator {
    fun validate(input: LoginSchema): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        // Validar email
        if (input.email.isBlank()) {
            errors["email"] = "El correo electrónico es un campo obligatorio"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(input.email).matches()) {
            errors["email"] = "No es un correo electrónico válido"
        }

        // Validar contraseña
        if (input.password.isBlank() || input.password.length < 2) {
            errors["password"] = "La contraseña es un campo obligatorio"
        }

        return errors
    }
}