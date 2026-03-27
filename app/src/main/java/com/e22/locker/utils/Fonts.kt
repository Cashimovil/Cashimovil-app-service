package com.e22.locker.utils

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.e22.locker.R

// Definir la familia de fuentes con los archivos locales en res/font
val poppinsFontFamily = FontFamily(
    Font(R.font.poppinsregular),  // Fuente regular
    Font(R.font.poppinsbold, weight = FontWeight.Bold)  // Fuente en negrita
)

// Crear el estilo de texto con la fuente
val fontPoppins = TextStyle(
    fontFamily = poppinsFontFamily,  // Aplica la fuente Poppins
    fontWeight = FontWeight.Normal,  // O usa FontWeight.Bold si es necesario
    fontSize = 16.sp
)
