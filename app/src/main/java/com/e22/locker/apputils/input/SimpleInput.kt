package com.e22.locker.apputils.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun SimpleInput(
    controller: TextFieldValue,
    label: String,
    placeholder: String,
    onValueChange: (TextFieldValue) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.Black
            ),
            modifier = Modifier.padding(bottom = 5.dp)
        )

        // Estilo para el contenedor del campo de texto
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.LightGray,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                )
                .padding(start = 10.dp)
        ) {
            BasicTextField(
                value = controller,
                onValueChange = { value -> onValueChange(value) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.Black),
                decorationBox = { innerTextField ->
                    Box(modifier = Modifier.padding(vertical = 18.dp, horizontal = 6.dp)) {
                        if (controller.text.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSimpleInput() {
    val text = remember { TextFieldValue() }
    SimpleInput(
        controller = text,
        label = "Username",
        placeholder = "Enter your username",
        onValueChange = { }
    )
}
