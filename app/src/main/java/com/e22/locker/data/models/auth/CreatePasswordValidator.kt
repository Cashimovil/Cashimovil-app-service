package com.e22.locker.data.models.auth

object CreatePasswordValidator {
    fun validate(input: CreatePasswordSchema): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        // Validar email
        if (input.email.isBlank()) {
            errors["email"] = "El correo electrónico es un campo obligatorio"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(input.email).matches()) {
            errors["email"] = "No es un correo electrónico válido"
        }

        // Expresión regular para contraseña segura
        val passwordPattern = Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$")

        // Validar contraseña
        if (input.password.isBlank()) {
            errors["password"] = "La contraseña es un campo obligatorio"
        } else if (!passwordPattern.matches(input.password)) {
            errors["password"] = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número"
        }

        // Validar confirmación de contraseña
        if (input.confirmPassword.isBlank()) {
            errors["confirmPassword"] = "Debe confirmar la contraseña"
        } else if (input.confirmPassword != input.password) {
            errors["confirmPassword"] = "Las contraseñas no coinciden"
        }

        return errors
    }
}
