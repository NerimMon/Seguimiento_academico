package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val FondoLogin = Color(0xFFF0F4F8)
private val AzulMarinoLogin = Color(0xFF284361)

@Composable
fun Pantalla1Login(
    onAutenticar: suspend (String, String) -> UsuarioLocal?,
    onLoginExitoso: (UsuarioLocal) -> Unit
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var usuarioTexto by remember { mutableStateOf("") }
    var contrasenaTexto by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }

    fun intentarIniciarSesion() {
        val u = usuarioTexto.trim()
        val p = contrasenaTexto.trim()
        if (u.isEmpty() || p.isEmpty()) {
            mensajeError = "Ingresa tu usuario y contraseña."
            return
        }
        focusManager.clearFocus()
        cargando = true
        mensajeError = null

        scope.launch {
            try {
                val encontrado = onAutenticar(u, p)
                if (encontrado != null) {
                    contrasenaTexto = ""
                    onLoginExitoso(encontrado)
                } else {
                    mensajeError = "Usuario o contraseña incorrectos."
                }
            } catch (_: Exception) {
                mensajeError = "No fue posible validar tus credenciales. Intenta de nuevo."
            } finally {
                cargando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoLogin)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Seguimiento Académico",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = AzulMarinoLogin
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuarioTexto,
            onValueChange = {
                usuarioTexto = it
                mensajeError = null
            },
            label = { Text("Usuario") },
            singleLine = true,
            enabled = !cargando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contrasenaTexto,
            onValueChange = {
                contrasenaTexto = it
                mensajeError = null
            },
            label = { Text("Contraseña") },
            singleLine = true,
            enabled = !cargando,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { intentarIniciarSesion() }
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { intentarIniciarSesion() },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulMarinoLogin)
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text("Iniciar sesión", fontWeight = FontWeight.Bold)
            }
        }
    }
}