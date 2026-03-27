package com.e22.locker.data.models.payments

import android.util.Patterns

object OxxoPayFormValidator {
    fun validate(input: OxxoPayFormSchema): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        if (input.email.trim().isBlank()) {
            errors["email"] = "El correo electrónico es obligatorio"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(input.email).matches()) {
            errors["email"] = "No es un correo electrónico válido"
        }

        val nameRegex = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")
        if (input.name.trim().isBlank()) {
            errors["name"] = "El nombre es obligatorio"
        } else if (input.name.length < 3) {
            errors["name"] = "El nombre debe tener al menos 3 letras"
        } else if (!nameRegex.matches(input.name)) {
            errors["name"] = "El nombre solo puede contener letras y espacios"
        }


        //val phone = input.phoneNumber.trim()
        // val phoneRegex = Regex("^\\+?52?\\d{10}\$") // +52 y luego 10 dígitos
        if (input.phoneNumber.trim().isBlank()) {
            errors["phoneNumber"] = "El número de teléfono es obligatorio"
        }

        if (input.phoneNumber.trim().length < 10) {
            errors["phoneNumber"] = "El número de teléfono debe tener al menos 10 dígitos."
        }

        return errors
    }
}