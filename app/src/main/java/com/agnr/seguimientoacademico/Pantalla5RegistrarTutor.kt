package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

data class TutorRegistroLocal(
    val nombres: String,
    val apellidoMaterno: String,
    val apellidoPaterno: String,
    val correo: String,
    val telefono: String,
    val usuario: String,
    val matriculasAlumnos: List<String>
)

@Composable
fun Pantalla5RegistrarTutor(
    onRegistrarTutorLocal: suspend (TutorRegistroLocal) -> Unit = {},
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
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    val matriculasAlumnos = remember { mutableStateListOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }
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
            text = "Registrar Tutor",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        CampoEtiquetadoLocal("Nombre(s):", nombres) {
            nombres = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal("Apellido Paterno:", apellidoPaterno) {
            apellidoPaterno = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal("Apellido Materno:", apellidoMaterno) {
            apellidoMaterno = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal(
            etiqueta = "Correo:",
            valor = correo,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        ) {
            correo = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal(
            etiqueta = "Telefono:",
            valor = telefono,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        ) {
            telefono = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal("Usuario:", usuario) {
            usuario = it
            errorValidacion = null
        }
        CampoEtiquetadoLocal("Clave:", clave) {
            clave = it
            errorValidacion = null
        }

        matriculasAlumnos.forEachIndexed { indice, valorMatricula ->
            val etiqueta = if (indice == 0) "Matricula alumno:" else "Matricula alumno ${indice + 1}:"
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = etiqueta,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A202C)
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = valorMatricula,
                onValueChange = { nuevoValor ->
                    matriculasAlumnos[indice] = nuevoValor
                    errorValidacion = null
                },
                placeholder = { Text("Ej. A01234", color = Color(0xFF8A94A6)) },
                trailingIcon = {
                    if (valorMatricula.isNotEmpty()) {
                        IconButton(onClick = { matriculasAlumnos[indice] = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar matrícula",
                                tint = Color(0xFF8A94A6)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            IconButton(
                onClick = { matriculasAlumnos.add("") }
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = "Agregar matrícula",
                    tint = azulOscuro,
                    modifier = Modifier.size(36.dp)
                )
            }

            if (matriculasAlumnos.size > 1) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { matriculasAlumnos.removeAt(matriculasAlumnos.lastIndex) }
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircleOutline,
                        contentDescription = "Quitar última matrícula",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        if (errorValidacion != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorValidacion.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB91C1C),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            enabled = !guardando,
            onClick = {
                val nombresLimpios = nombres.trim()
                val apPaternoLimpio = apellidoPaterno.trim()
                val apMaternoLimpio = apellidoMaterno.trim()
                val correoLimpio = correo.trim().lowercase()
                val telefonoLimpio = telefono.trim()
                val usuarioLimpio = usuario.trim()
                val claveLimpia = clave.trim()
                val matriculasLimpias = matriculasAlumnos
                    .map { it.trim().uppercase() }
                    .filter { it.isNotBlank() }
                    .distinct()

                if (
                    nombresLimpios.isBlank() &&
                    usuarioLimpio.isBlank() &&
                    correoLimpio.isBlank() &&
                    matriculasLimpias.isEmpty()
                ) {
                    errorValidacion = "Ingresa usuario, nombre, correo o al menos una matrícula de alumno."
                    return@Button
                }

                val usuarioLogin = usuarioLimpio
                    .ifBlank { correoLimpio }
                    .ifBlank { matriculasLimpias.firstOrNull().orEmpty() }

                scope.launch {
                    guardando = true
                    try {
                        val tutorRegistro = TutorRegistroLocal(
                            nombres = nombresLimpios,
                            apellidoMaterno = apMaternoLimpio,
                            apellidoPaterno = apPaternoLimpio,
                            correo = correoLimpio,
                            telefono = telefonoLimpio,
                            usuario = usuarioLogin,
                            matriculasAlumnos = matriculasLimpias
                        )
                        onRegistrarTutorLocal(tutorRegistro)

                        if (usuarioLogin.isNotBlank()) {
                            val nombreCompleto = listOf(nombresLimpios, apPaternoLimpio, apMaternoLimpio)
                                .filter { it.isNotBlank() }
                                .joinToString(" ")
                                .ifBlank { usuarioLogin }

                            val contrasenaFinal = claveLimpia
                                .ifBlank { matriculasLimpias.firstOrNull() ?: "1234" }

                            val usuarioPreparado = UsuarioLocal(
                                usuario = usuarioLogin,
                                contrasena = contrasenaFinal,
                                rol = RolUsuario.PADRE_DE_FAMILIA,
                                nombre = nombreCompleto,
                                puesto = "Tutor"
                            )
                            onRegistrarUsuarioLocal(usuarioPreparado)
                        }

                        nombres = ""
                        apellidoMaterno = ""
                        apellidoPaterno = ""
                        correo = ""
                        telefono = ""
                        usuario = ""
                        clave = ""
                        matriculasAlumnos.clear()
                        matriculasAlumnos.add("")
                        errorValidacion = null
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