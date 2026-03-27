package com.e22.locker.apputils.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.e22.locker.apputils.input.icons.PasswordVisibilityIcon
import com.e22.locker.ui.theme.blackColor
import com.e22.locker.ui.theme.inputBorderColor
import com.e22.locker.ui.theme.primaryColor

@Composable
fun OutlinedTextInput(
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    value: String = "",
    onValueChange: (String) -> Unit = {},
    isPasswordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    placeholder: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onlyNumbers: Boolean = false
) {

    var isFocused by remember { mutableStateOf(false) }
    val interactionSource =
        remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val mergedKeyboardOptions = keyboardOptions.copy(keyboardType = keyboardType)

    Box(
        modifier = Modifier
            .border(
                width = 1.dp,
                color = if (isFocused) primaryColor else inputBorderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .background(
                color = Color.White,
                shape = RoundedCornerShape(8.dp)
            )
            .height(40.dp)
            .padding(start = 8.dp, end = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            BasicTextField(
                keyboardOptions = mergedKeyboardOptions,
                value = value,
                onValueChange = {
                    if (!onlyNumbers || it.all { char -> char.isDigit() }) {
                        onValueChange(it)
                    }
                },
                textStyle = TextStyle(fontSize = 16.sp, color = blackColor),
                modifier = modifier
                    .weight(1f)
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                interactionSource = interactionSource,
                visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else visualTransformation,
                singleLine = singleLine,
                decorationBox = { innerTextField ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxHeight()// Ensure the box takes the full width and height
                    ) {

                        // Placeholder
                        Box(Modifier.weight(1f)) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder.toString(),
                                    style = LocalTextStyle.current.copy(
                                        color = Color.Gray,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                            innerTextField()
                        }
                        // Icon on the right
                        if (isPassword) {
                            IconButton(onClick = onPasswordToggle) {
                                PasswordVisibilityIcon(isVisible = !isPasswordVisible)
                            }
                        }

                    }
                },
                keyboardActions = keyboardActions,
            )
        }
    }
}
