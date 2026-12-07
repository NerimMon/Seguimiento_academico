package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private fun normalizarGradoAlumno(valor: String): String =
    valor.removePrefix("Grupo ")
        .replace("°", "")
        .replace(" ", "")
        .trim()
        .uppercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pantalla6RegistrarAlumno(
    gruposDisponibles: List<GrupoLocal> = emptyList(),
    onGuardarAlumno: suspend (AlumnoLocal) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {},
    onRegistrarClick: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val scope = rememberCoroutineScope()

    val opcionesGrupos = remember(gruposDisponibles) {
        gruposDisponibles
            .map { normalizarGradoAlumno(it.grupo) }
            .filter { it.isNotBlank() }
            .distinct()
    }

    var matricula by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var apellidoMaterno by remember { mutableStateOf("") }
    var apellidoPaterno by remember { mutableStateOf("") }
    var dd by remember { mutableStateOf("") }
    var mm by remember { mutableStateOf("") }
    var yyyy by remember { mutableStateOf("") }
    var correoTutor by remember { mutableStateOf("") }
    var grado by remember { mutableStateOf(opcionesGrupos.firstOrNull().orEmpty()) }
    var menuGrupoExpandido by remember { mutableStateOf(false) }

    var errorValidacion by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

    LaunchedEffect(opcionesGrupos) {
        if (opcionesGrupos.isEmpty()) {
            grado = ""
        } else if (grado !in opcionesGrupos) {
            grado = opcionesGrupos.first()
        }
    }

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
            text = "Registrar alumno",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        CampoEtiquetadoLocal(
            etiqueta = "Matricula:",
            valor = matricula,
            placeholderTexto = "Ej. A01234"
        ) {
            matricula = it
            errorValidacion = null
        }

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

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Fecha de Nacimiento:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CampoFechaCorto(
                hint = "DD",
                valor = dd,
                maxLongitud = 2,
                modifier = Modifier.weight(1f)
            ) { nuevo ->
                if (nuevo.all { it.isDigit() }) {
                    dd = nuevo
                    errorValidacion = null
                }
            }
            CampoFechaCorto(
                hint = "MM",
                valor = mm,
                maxLongitud = 2,
                modifier = Modifier.weight(1f)
            ) { nuevo ->
                if (nuevo.all { it.isDigit() }) {
                    mm = nuevo
                    errorValidacion = null
                }
            }
            CampoFechaCorto(
                hint = "YYYY",
                valor = yyyy,
                maxLongitud = 4,
                modifier = Modifier.weight(1.3f)
            ) { nuevo ->
                if (nuevo.all { it.isDigit() }) {
                    yyyy = nuevo
                    errorValidacion = null
                }
            }
        }

        CampoEtiquetadoLocal(
            etiqueta = "Correo del tutor:",
            valor = correoTutor,
            placeholderTexto = "tutor@correo.com",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        ) {
            correoTutor = it
            errorValidacion = null
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Grupo / Grado:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C)
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (opcionesGrupos.isEmpty()) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                readOnly = true,
                enabled = false,
                placeholder = {
                    Text(
                        text = "No hay grupos registrados en la base de datos",
                        color = Color(0xFF8A94A6)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = Color(0xFFF1F5F9),
                    disabledTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ExposedDropdownMenuBox(
                expanded = menuGrupoExpandido,
                onExpandedChange = {
                    if (!guardando) {
                        menuGrupoExpandido = !menuGrupoExpandido
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = grado,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Selecciona un grupo",
                            color = Color(0xFF8A94A6)
                        )
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuGrupoExpandido)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = !guardando)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuGrupoExpandido,
                    onDismissRequest = { menuGrupoExpandido = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    opcionesGrupos.forEach { grupoOpcion ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = grupoOpcion,
                                    color = Color(0xFF1A202C),
                                    fontWeight = if (grupoOpcion == grado) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                grado = grupoOpcion
                                menuGrupoExpandido = false
                                errorValidacion = null
                            }
                        )
                    }
                }
            }
        }

        if (errorValidacion != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorValidacion.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB91C1C),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            enabled = !guardando && opcionesGrupos.isNotEmpty(),
            onClick = {
                val matriculaLimpia = matricula.trim().uppercase()
                val nombresLimpios = nombres.trim()
                val apPaternoLimpio = apellidoPaterno.trim()
                val apMaternoLimpio = apellidoMaterno.trim()
                val correoLimpio = correoTutor.trim().lowercase()
                val gradoLimpio = normalizarGradoAlumno(grado)

                if (matriculaLimpia.isEmpty()) {
                    errorValidacion = "Ingresa la matrícula del alumno."
                    return@Button
                }
                if (nombresLimpios.isEmpty() && apPaternoLimpio.isEmpty()) {
                    errorValidacion = "Ingresa el nombre o apellido del alumno."
                    return@Button
                }
                if (gradoLimpio.isEmpty() || gradoLimpio !in opcionesGrupos) {
                    errorValidacion = "Selecciona un grupo registrado en la base de datos."
                    return@Button
                }

                val diaFormateado = dd.trim().takeIf { it.isNotEmpty() }?.padStart(2, '0')
                val mesFormateado = mm.trim().takeIf { it.isNotEmpty() }?.padStart(2, '0')
                val anioFormateado = yyyy.trim().takeIf { it.isNotEmpty() }

                val fechaFormateada = if (diaFormateado != null || mesFormateado != null || anioFormateado != null) {
                    listOf(
                        diaFormateado ?: "--",
                        mesFormateado ?: "--",
                        anioFormateado ?: "----"
                    ).joinToString("/")
                } else {
                    ""
                }

                scope.launch {
                    guardando = true
                    try {
                        onGuardarAlumno(
                            AlumnoLocal(
                                matricula = matriculaLimpia,
                                nombres = nombresLimpios,
                                apellidoMaterno = apMaternoLimpio,
                                apellidoPaterno = apPaternoLimpio,
                                fechaNacimiento = fechaFormateada,
                                correoTutor = correoLimpio,
                                grado = gradoLimpio
                            )
                        )

                        matricula = ""
                        nombres = ""
                        apellidoMaterno = ""
                        apellidoPaterno = ""
                        dd = ""
                        mm = ""
                        yyyy = ""
                        correoTutor = ""
                        grado = opcionesGrupos.firstOrNull().orEmpty()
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

@Composable
private fun CampoFechaCorto(
    hint: String,
    valor: String,
    maxLongitud: Int,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { nuevo ->
            if (nuevo.length <= maxLongitud) {
                onValueChange(nuevo)
            }
        },
        placeholder = {
            Text(
                text = hint,
                color = Color(0xFF8A94A6),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        modifier = modifier
    )
}