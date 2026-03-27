package com.e22.locker.apputils.buttons

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.e22.locker.ui.theme.primaryColor
import com.e22.locker.ui.theme.textButtonColor


@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    backgroundColor: Color = primaryColor,
    modifier: Modifier = Modifier.fillMaxWidth(),
    fontSize: TextUnit = 16.sp,
    enabled: Boolean = true
) {

    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor,
            contentColor = textButtonColor
        )
    ) {
        Text(
            text,
            fontSize = fontSize,
            textAlign = TextAlign.Center
        )
    }
}