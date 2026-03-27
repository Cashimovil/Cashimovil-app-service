package com.e22.locker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.TelephonyManager
import android.util.Log
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.e22.locker.apputils.buttons.CustomButton
import com.e22.locker.apputils.input.OutlinedTextInput
import com.e22.locker.data.models.auth.LoginSchema
import com.e22.locker.data.models.auth.LoginValidator
import com.e22.locker.domain.model.ApiResponse
import com.e22.locker.ui.theme.CustomTypography
import com.e22.locker.ui.theme.blackLabelColor
import com.e22.locker.ui.theme.redErrorTextColor
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminPolicyComplianceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("close", true)
        startActivity(intent)
        setResult(RESULT_OK)
        finish()

        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            AdminPolicyComplianceActivityEntryPoint::class.java
        )

        val enableDeviceUseCase = entryPoint.enableDeviceUseCase()

        setContent {
            val telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

            var imei1: String
            var imei2: String
            try {
                imei1 = telephonyManager.getImei(0) ?: ""
                imei2 = telephonyManager.getImei(1) ?: ""
            } catch (e: Exception) {
                imei1 = "000000000000000"
                imei2 = "000000000000000"
            }


            AdminPolicyComplianceScreen(
                imei1 = imei1,
                imei2 = imei2,
                enableDevice = { i1, i2, user, pass ->
                    Log.d("REGISTRO", "Llamando enableDevice con user=$user, pass=$pass")
                    enableDeviceUseCase.run(i1, i2, user, pass).let { response ->
                        when (response) {
                            is ApiResponse.Success -> ApiResponse.Success(Unit)
                            is ApiResponse.Error -> ApiResponse.Error(
                                response.code,
                                response.message
                            )

                            is ApiResponse.Loading -> ApiResponse.Loading
                        }
                    }
                },
                onSuccess = {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    intent.putExtra("close", true)
                    startActivity(intent)
                    setResult(RESULT_OK)
                    finish()
                }
            )
        }
    }
}

@Composable
fun AdminPolicyComplianceScreen(
    imei1: String,
    imei2: String,
    enableDevice: suspend (String, String, String, String) -> ApiResponse<Unit>,
    onSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var passwordErrors by remember { mutableStateOf(false) }
    var passwordMessage by remember { mutableStateOf("") }
    var emailErrors by remember { mutableStateOf(false) }
    var emailMessage by remember { mutableStateOf("") }

    val passwordVisible = rememberSaveable { mutableStateOf(false) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.large_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .width(180.dp)
                    .padding(bottom = 20.dp)
            )

            Text(
                text = "¡Finaliza tu venta!",
                style = CustomTypography.titleLarge
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Por favor, ingresa tu usuario y contraseña para registrar la venta del dispositivo.",
                style = CustomTypography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(30.dp))

            Text(
                text = "Correo electrónico del vendedor",
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (emailErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = stringResource(R.string.email_placeholder),
                value = username,
                onValueChange = { username = it },
                keyboardType = KeyboardType.Email,
            )

            if (emailErrors) {
                Text(
                    text = emailMessage,
                    style = CustomTypography.labelSmall,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    textAlign = TextAlign.Start,
                    color = redErrorTextColor,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.enter_password),
                style = CustomTypography.labelSmall,
                fontSize = 15.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
                color = if (passwordErrors) redErrorTextColor else blackLabelColor
            )

            Spacer(modifier = Modifier.height(5.dp))

            OutlinedTextInput(
                placeholder = stringResource(R.string.placeholder_contrasena),
                value = password,
                isPassword = true,
                onValueChange = { password = it },
                isPasswordVisible = passwordVisible.value,
                onPasswordToggle = { passwordVisible.value = !passwordVisible.value },
                keyboardType = KeyboardType.Password,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (passwordErrors) {
                Text(
                    text = passwordMessage,
                    style = CustomTypography.labelSmall,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp),
                    textAlign = TextAlign.Start,
                    color = redErrorTextColor,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            CustomButton(
                onClick = {
                    val validationErrors = LoginValidator.validate(
                        LoginSchema(username, password, false)
                    )

                    if (validationErrors.isEmpty()) {
                        emailErrors = false
                        emailMessage = ""
                        passwordErrors = false
                        passwordMessage = ""
                        loading = true
                        error = null

                        CoroutineScope(Dispatchers.Main).launch {
                            try {
                                when (val result = enableDevice(imei1, imei2, username, password)) {
                                    is ApiResponse.Success -> onSuccess()
                                    is ApiResponse.Error -> error =
                                        result.message ?: "Error inesperado"

                                    else -> {}
                                }
                            } catch (e: Exception) {
                                error = e.message
                            } finally {
                                loading = false
                            }
                        }
                    } else {
                        validationErrors.forEach {
                            when (it.key) {
                                "email" -> {
                                    emailErrors = true
                                    emailMessage = it.value
                                }

                                "password" -> {
                                    passwordErrors = true
                                    passwordMessage = it.value
                                }
                            }
                        }

                        if (!validationErrors.containsKey("email")) {
                            emailErrors = false
                            emailMessage = ""
                        }

                        if (!validationErrors.containsKey("password")) {
                            passwordErrors = false
                            passwordMessage = ""
                        }
                    }
                },
                text = if (loading) "Registrando dispositivo..." else "Registrar dispositivo",
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            )

            error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun AdminPolicyCompliancePreview() {
    AdminPolicyComplianceScreen(
        imei1 = "1234567890",
        imei2 = "0987654321",
        enableDevice = { _, _, _, _ -> ApiResponse.Success(Unit) },
        onSuccess = {}
    )
}
