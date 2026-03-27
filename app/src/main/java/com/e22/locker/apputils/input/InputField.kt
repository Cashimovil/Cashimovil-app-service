package com.e22.locker.apputils.input

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.e22.locker.apputils.input.icons.PasswordVisibilityIcon
import com.e22.locker.ui.theme.whiteColor

@Composable
fun CustomInputField(
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    value: String = "",
    onValueChange: (String) -> Unit = {},
    isPasswordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardOptions: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    placeholder: String? = null
) {

    val keyboardType = keyboardOptions
    // TextInputLayout simulada
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {

        Spacer(modifier = Modifier.height(5.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = (placeholder ?: label)) },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = onPasswordToggle) {
                        PasswordVisibilityIcon(isVisible = !isPasswordVisible)
                    }
                }
            },
            visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else visualTransformation,
            singleLine = singleLine,
            shape = RoundedCornerShape(5.dp),
            colors = TextFieldDefaults.colors(
                cursorColor = Color.Black,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = whiteColor,
                unfocusedContainerColor = whiteColor
            ),
        )
    }
}