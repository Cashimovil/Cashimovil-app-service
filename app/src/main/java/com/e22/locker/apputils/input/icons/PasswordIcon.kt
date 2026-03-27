package com.e22.locker.apputils.input.icons

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.e22.locker.R

@Composable
fun PasswordVisibilityIcon(isVisible: Boolean) {
    val icon = if (isVisible) {
        painterResource(
            R.drawable.baseline_visibility_24
        ) // Replace with your visible icon resource
    } else {
        painterResource(R.drawable.baseline_visibility_off_24) // Replace with your hidden icon resource
    }
    Icon(
        painter = icon,
        contentDescription = if (isVisible) "Hide password" else "Show password"
    )
}