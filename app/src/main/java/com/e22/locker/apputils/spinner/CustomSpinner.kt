package com.e22.locker.apputils.spinner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.e22.locker.ui.theme.lightGrayColor
import com.e22.locker.ui.theme.whiteColor

@Composable
fun CustomSpinner(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Row(modifier = Modifier.padding(end = 5.dp)) {
        Box(Modifier.height(40.dp)) {

            Box(Modifier.clickable { expanded = true }) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .border(0.3.dp, Color.Gray, shape = RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .padding(10.dp), verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedItem,
                        modifier = Modifier
                            .clickable { expanded = true }
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .width(100.dp)
                    .wrapContentHeight()
                    .background(whiteColor),// Ajusta la altura dinámicamente según el contenido
            ) {
                items.forEach { item ->
                    val isSelected = item == selectedItem
                    DropdownMenuItem(
                        modifier = Modifier.background(if (isSelected) lightGrayColor else whiteColor),
                        onClick = {
                            onItemSelected(item) // Actualiza el item seleccionado
                            expanded = false // Cierra el menú
                        },
                        text = { Text(item) }
                    )
                }
            }
        }
    }


}


@Composable
fun Arrow(
    direction: String,
    onClick: () -> Unit = {}
) {

    Row(
        Modifier
            .padding(start = 5.dp)
            .clickable { onClick() }) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(40.dp)
        ) {
            Row(
                modifier = Modifier
                    .border(
                        0.3.dp,
                        Color.Gray,
                        shape = RoundedCornerShape(8.dp)
                    ) // Borde gris y bordes redondeados
                    .clip(RoundedCornerShape(12.dp)) // Asegura que los bordes sean redondeados
                    .padding(10.dp)
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.Center, // Centra el contenido
                verticalAlignment = Alignment.CenterVertically // Centra verticalmente el contenido
            ) {
                Icon(
                    imageVector = when (direction) {
                        "left" -> Icons.AutoMirrored.Filled.ArrowBack
                        "right" -> Icons.AutoMirrored.Filled.ArrowForward
                        else -> Icons.AutoMirrored.Filled.ArrowForward
                    },
                    modifier = Modifier.width(15.dp),
                    contentDescription = null
                )
            }
        }
    }

}

@Composable
@Preview
fun ExampleScreen() {
    val items = listOf("10", "20", "30", "40", "50")
    var selectedItem by remember { mutableStateOf(items.first()) }

    CustomSpinner(
        items = items,
        selectedItem = selectedItem,
        onItemSelected = { newItem ->
            selectedItem = newItem  // Actualiza el ítem seleccionado
        }
    )
}

@Composable
@Preview
fun ArrowPreview() {
    Arrow("right")

}