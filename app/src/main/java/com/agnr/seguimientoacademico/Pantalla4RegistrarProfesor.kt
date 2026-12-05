package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun Pantalla4RegistrarProfesor(
    onGuardarProfesor: suspend (ProfesorLocal) -> Unit = {},
    onRegistrarUsuarioLocal: suspend (UsuarioLocal) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {},
    onRegistrarClick: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val scope = rememberCoroutineScope()

    var nombres by remember { mutableStateOf("") }
    var apellidoMaterno by remember { mutableStateOf("") }
    var apellidoPaterno by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var numeroEmpleado by remember { mutableStateOf("") }
    var materias by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }

    var mensajeError by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Perfil",
            esCuestionario = true,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Registrar profesor",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        CampoEtiquetadoLocal("Nombre(s):", nombres) {
            nombres = it
            mensajeError = null
        }
        CampoEtiquetadoLocal("Apellido Paterno:", apellidoPaterno) {
            apellidoPaterno = it
            mensajeError = null
        }
        CampoEtiquetadoLocal("Apellido Materno:", apellidoMaterno) {
            apellidoMaterno = it
            mensajeError = null
        }
        CampoEtiquetadoLocal(
            etiqueta = "Correo:",
            valor = correo,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        ) {
            correo = it
            mensajeError = null
        }
        CampoEtiquetadoLocal(
            etiqueta = "Telefono:",
            valor = telefono,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        ) {
            telefono = it
            mensajeError = null
        }
        CampoEtiquetadoLocal(
            etiqueta = "Numero de empleado:",
            valor = numeroEmpleado,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        ) {
            numeroEmpleado = it
            mensajeError = null
        }
        CampoEtiquetadoLocal("Materias:", materias) {
            materias = it
            mensajeError = null
        }
        CampoEtiquetadoLocal("Clave:", clave) {
            clave = it
            mensajeError = null
        }

        mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            enabled = !guardando,
            onClick = {
                val nombresLimpios = nombres.trim()
                val apPaternoLimpio = apellidoPaterno.trim()
                val apMaternoLimpio = apellidoMaterno.trim()
                val correoLimpio = correo.trim().lowercase()
                val telefonoLimpio = telefono.trim()
                val numEmpleadoLimpio = numeroEmpleado.trim()
                val materiasLimpias = materias.trim()
                val claveLimpia = clave.trim()

                if (nombresLimpios.isEmpty() || apPaternoLimpio.isEmpty()) {
                    mensajeError = "Ingresa al menos el nombre y el apellido paterno."
                    return@Button
                }
                if (numEmpleadoLimpio.isEmpty() && correoLimpio.isEmpty()) {
                    mensajeError = "Ingresa el número de empleado o el correo institucional."
                    return@Button
                }

                scope.launch {
                    guardando = true
                    try {
                        val profesor = ProfesorLocal(
                            nombres = nombresLimpios,
                            apellidoMaterno = apMaternoLimpio,
                            apellidoPaterno = apPaternoLimpio,
                            correo = correoLimpio,
                            telefono = telefonoLimpio,
                            numeroEmpleado = numEmpleadoLimpio,
                            materias = materiasLimpias
                        )
                        onGuardarProfesor(profesor)

                        val usuarioLogin = if (correoLimpio.contains("@")) {
                            correoLimpio.substringBefore("@").trim()
                        } else {
                            correoLimpio.ifBlank { numEmpleadoLimpio }
                        }

                        if (usuarioLogin.isNotEmpty() && claveLimpia.isNotEmpty()) {
                            val nombreCompleto = listOf(nombresLimpios, apPaternoLimpio, apMaternoLimpio)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")
                                .ifBlank { numEmpleadoLimpio }

                            val usuarioPreparado = UsuarioLocal(
                                usuario = usuarioLogin,
                                contrasena = claveLimpia,
                                rol = RolUsuario.MAESTRO,
                                nombre = nombreCompleto,
                                puesto = if (materiasLimpias.isNotBlank()) {
                                    "Maestro - $materiasLimpias"
                                } else {
                                    "Maestro"
                                }
                            )
                            onRegistrarUsuarioLocal(usuarioPreparado)
                        }

                        nombres = ""
                        apellidoPaterno = ""
                        apellidoMaterno = ""
                        correo = ""
                        telefono = ""
                        numeroEmpleado = ""
                        materias = ""
                        clave = ""
                        mensajeError = null
                        onRegistrarClick()
                    } finally {
                        guardando = false
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulOscuro),
            modifier = Modifier
                .width(220.dp)
                .height(52.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = "Registrar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
internal fun CampoEtiquetadoLocal(
    etiqueta: String,
    valor: String,
    placeholderTexto: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit
) {
    Spacer(modifier = Modifier.height(14.dp))
    Text(
        text = etiqueta,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1A202C)
    )
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        placeholder = { Text(placeholderTexto, color = Color(0xFF8A94A6)) },
        trailingIcon = {
            if (valor.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Limpiar campo",
                        tint = Color(0xFF8A94A6)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}