package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agnr.seguimientoacademico.AlumnoLocal
import com.agnr.seguimientoacademico.BarraSuperiorPantalla
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProfesorReporteActividad(
    alumnos: List<AlumnoLocal>,
    onGuardarReporte: suspend (
        tipo: String,
        alumnoNombre: String,
        titulo: String,
        observaciones: String,
        fechaRegistro: Long
    ) -> Boolean = { _, _, _, _, _ -> true },
    onAbrirMenu: () -> Unit,
    onRegresar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val tiposReporte = remember { listOf("Avance académico", "Conducta", "Participación") }
    val opcionesAlumno = remember(alumnos) {
        alumnos.map { alumno ->
            val nombreCompleto = "${alumno.nombres} ${alumno.apellidoPaterno} ${alumno.apellidoMaterno}"
                .replace(Regex("\\s+"), " ")
                .trim()
            "$nombreCompleto (${alumno.grado})"
        }
    }

    var tipoSeleccionado by remember { mutableStateOf(tiposReporte.first()) }
    var menuTipoAbierto by remember { mutableStateOf(false) }

    var alumnoSeleccionado by remember(opcionesAlumno) {
        mutableStateOf(opcionesAlumno.firstOrNull().orEmpty())
    }
    var menuAlumnoAbierto by remember { mutableStateOf(false) }

    var titulo by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var mensajeEstado by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            BarraSuperiorPantalla(
                tituloSeccion = "Reporte de actividad",
                esCuestionario = true,
                onAbrirMenu = onAbrirMenu,
                onRegresarConfirmado = onRegresar
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = menuTipoAbierto,
                onExpandedChange = { menuTipoAbierto = !menuTipoAbierto }
            ) {
                OutlinedTextField(
                    value = tipoSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de reporte") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoAbierto) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = menuTipoAbierto,
                    onDismissRequest = { menuTipoAbierto = false }
                ) {
                    tiposReporte.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo) },
                            onClick = {
                                tipoSeleccionado = tipo
                                menuTipoAbierto = false
                            }
                        )
                    }
                }
            }

            if (opcionesAlumno.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = menuAlumnoAbierto,
                    onExpandedChange = { menuAlumnoAbierto = !menuAlumnoAbierto }
                ) {
                    OutlinedTextField(
                        value = alumnoSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Alumno") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAlumnoAbierto) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = menuAlumnoAbierto,
                        onDismissRequest = { menuAlumnoAbierto = false }
                    ) {
                        opcionesAlumno.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    alumnoSeleccionado = opcion
                                    menuAlumnoAbierto = false
                                }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = alumnoSeleccionado,
                    onValueChange = { alumnoSeleccionado = it },
                    label = { Text("Nombre del alumno") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = titulo,
                onValueChange = {
                    titulo = it
                    mensajeEstado = null
                },
                label = { Text("Título del reporte") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = observaciones,
                onValueChange = {
                    observaciones = it
                    mensajeEstado = null
                },
                label = { Text("Observaciones") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (mensajeEstado != null) {
                Text(
                    text = mensajeEstado!!,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val tituloLimpio = titulo.trim()
                    val obsLimpias = observaciones.trim()
                    if (tituloLimpio.isEmpty() || obsLimpias.isEmpty()) {
                        mensajeEstado = "Completa el título y las observaciones."
                        return@Button
                    }

                    guardando = true
                    scope.launch {
                        try {
                            val ok = onGuardarReporte(
                                tipoSeleccionado,
                                alumnoSeleccionado.trim(),
                                tituloLimpio,
                                obsLimpias,
                                System.currentTimeMillis()
                            )
                            mensajeEstado = if (ok) {
                                "Reporte guardado y sincronizado."
                            } else {
                                "Reporte guardado localmente pendiente de sync."
                            }
                            titulo = ""
                            observaciones = ""
                        } finally {
                            guardando = false
                        }
                    }
                }
            ) {
                Text(if (guardando) "Guardando..." else "Guardar reporte")
            }
        }
    }
}