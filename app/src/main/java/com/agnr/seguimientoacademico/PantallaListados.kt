package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun PantallaListadoAlumnos(
    alumnos: List<AlumnoLocal> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Alumnos",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (alumnos.isEmpty()) {
            Text(
                text = "No hay alumnos almacenados",
                color = Color(0xFF64748B),
                modifier = Modifier
                    .padding(top = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(
                    items = alumnos,
                    key = { "${it.matricula}_${it.nombres}_${it.apellidoPaterno}" }
                ) { alumno ->
                    val nombreCompleto = listOf(
                        alumno.nombres,
                        alumno.apellidoPaterno,
                        alumno.apellidoMaterno
                    ).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
                        .ifBlank { alumno.matricula }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = nombreCompleto,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = azulOscuro
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Matricula: ${alumno.matricula.ifBlank { "Sin matrícula" }}",
                                fontSize = 14.sp,
                                color = Color(0xFF1A202C)
                            )
                            Text(
                                text = "Grado: ${alumno.grado.ifBlank { "No asignado" }}",
                                fontSize = 14.sp,
                                color = Color(0xFF475569)
                            )
                            Text(
                                text = "Fecha de Nacimiento: ${alumno.fechaNacimiento.ifBlank { "No registrada" }}",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "Correo del tutor: ${alumno.correoTutor.ifBlank { "No registrado" }}",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaListadoProfesores(
    profesores: List<ProfesorLocal> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Profesores",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (profesores.isEmpty()) {
            Text(
                text = "No hay profesores almacenados",
                color = Color(0xFF64748B),
                modifier = Modifier
                    .padding(top = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(
                    items = profesores,
                    key = { "${it.numeroEmpleado}_${it.correo}_${it.nombres}" }
                ) { profesor ->
                    val nombreCompleto = listOf(
                        profesor.nombres,
                        profesor.apellidoPaterno,
                        profesor.apellidoMaterno
                    ).map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
                        .ifBlank { profesor.numeroEmpleado.ifBlank { profesor.correo } }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = nombreCompleto,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = azulOscuro
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Numero de empleado: ${profesor.numeroEmpleado.ifBlank { "No asignado" }}",
                                fontSize = 14.sp,
                                color = Color(0xFF1A202C)
                            )
                            Text(
                                text = "Materias: ${profesor.materias.ifBlank { "No especificadas" }}",
                                fontSize = 14.sp,
                                color = Color(0xFF475569)
                            )
                            Text(
                                text = "Correo: ${profesor.correo.ifBlank { "No registrado" }}",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "Telefono: ${profesor.telefono.ifBlank { "No registrado" }}",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaListadoGrupos(
    grupos: List<GrupoLocal> = emptyList(),
    profesoresDisponibles: List<ProfesorLocal> = emptyList(),
    onActualizarGrupo: suspend (grupoAnterior: String, grupoActualizado: GrupoLocal) -> Unit = { _, _ -> },
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val azulClaro = Color(0xFFDCE6F1)
    val scope = rememberCoroutineScope()

    var grupoEnEdicion by remember { mutableStateOf<GrupoLocal?>(null) }
    var nombreGrupoEditado by remember { mutableStateOf("") }
    var profesoresAsignados by remember { mutableStateOf<List<String>>(emptyList()) }
    var nuevoProfesorTexto by remember { mutableStateOf("") }
    var errorEdicion by remember { mutableStateOf<String?>(null) }
    var guardandoEdicion by remember { mutableStateOf(false) }

    val sugerenciasProfesores = remember(profesoresDisponibles, profesoresAsignados) {
        profesoresDisponibles
            .map { prof ->
                listOf(prof.nombres, prof.apellidoPaterno, prof.apellidoMaterno)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .joinToString(" ")
                    .ifBlank { prof.numeroEmpleado.trim() }
            }
            .filter { it.isNotBlank() }
            .distinct()
            .filterNot { candidato ->
                profesoresAsignados.any { actual -> actual.equals(candidato, ignoreCase = true) }
            }
    }

    val abrirEditor: (GrupoLocal) -> Unit = { item ->
        grupoEnEdicion = item
        nombreGrupoEditado = item.grupo
        profesoresAsignados = item.profesores.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        nuevoProfesorTexto = ""
        errorEdicion = null
    }

    val cerrarEditor: () -> Unit = {
        if (!guardandoEdicion) {
            grupoEnEdicion = null
            errorEdicion = null
        }
    }

    val agregarProfesorALista: (String) -> Unit = { rawNombre ->
        val limpio = rawNombre.trim()
        if (limpio.isEmpty()) {
            errorEdicion = "Escribe o selecciona el nombre de un profesor."
        } else if (profesoresAsignados.any { it.equals(limpio, ignoreCase = true) }) {
            errorEdicion = "Ese profesor ya está asignado al grupo."
        } else {
            profesoresAsignados = profesoresAsignados + limpio
            nuevoProfesorTexto = ""
            errorEdicion = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Grupos",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (grupos.isEmpty()) {
            Text(
                text = "No hay grupos almacenados",
                color = Color(0xFF64748B),
                modifier = Modifier
                    .padding(top = 24.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(
                    items = grupos,
                    key = { it.grupo }
                ) { itemGrupo ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Grupo: ${itemGrupo.grupo}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = azulOscuro,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { abrirEditor(itemGrupo) }) {
                                    Text(
                                        text = "Modificar",
                                        fontWeight = FontWeight.Bold,
                                        color = azulOscuro
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            val textoProfesores = itemGrupo.profesores
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .ifEmpty { listOf("Sin profesores asignados") }
                                .joinToString(", ")

                            Text(
                                text = "Profesores: $textoProfesores",
                                fontSize = 14.sp,
                                color = Color(0xFF475569)
                            )
                        }
                    }
                }
            }
        }
    }

    val original = grupoEnEdicion
    if (original != null) {
        AlertDialog(
            onDismissRequest = cerrarEditor,
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Modificar grupo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = azulOscuro
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Nombre / Clave del grupo:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                    OutlinedTextField(
                        value = nombreGrupoEditado,
                        onValueChange = {
                            nombreGrupoEditado = it
                            errorEdicion = null
                        },
                        singleLine = true,
                        placeholder = { Text("Ej. 3A") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Agregar profesor:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = nuevoProfesorTexto,
                            onValueChange = {
                                nuevoProfesorTexto = it
                                errorEdicion = null
                            },
                            singleLine = true,
                            placeholder = { Text("Nombre del profesor") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { agregarProfesorALista(nuevoProfesorTexto) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = azulOscuro)
                        ) {
                            Text("Agregar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (sugerenciasProfesores.isNotEmpty()) {
                        Text(
                            text = "Profesores registrados disponibles:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            sugerenciasProfesores.forEach { sugerencia ->
                                Text(
                                    text = "+ $sugerencia",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = azulOscuro,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(azulClaro)
                                        .clickable { agregarProfesorALista(sugerencia) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Profesores asignados (${profesoresAsignados.size}):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C)
                    )

                    if (profesoresAsignados.isEmpty()) {
                        Text(
                            text = "Sin profesores en este grupo.",
                            fontSize = 13.sp,
                            color = Color(0xFF64748B)
                        )
                    } else {
                        profesoresAsignados.forEach { profNombre ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(fondo, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = profNombre,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1A202C),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        profesoresAsignados = profesoresAsignados.filterNot { it == profNombre }
                                        errorEdicion = null
                                    }
                                ) {
                                    Text(
                                        text = "Quitar",
                                        fontSize = 12.sp,
                                        color = Color(0xFFB91C1C),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (errorEdicion != null) {
                        Text(
                            text = errorEdicion.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB91C1C)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !guardandoEdicion,
                    onClick = {
                        val grupoLimpio = nombreGrupoEditado.trim().uppercase()
                        if (grupoLimpio.isEmpty()) {
                            errorEdicion = "El nombre del grupo no puede estar vacío."
                            return@Button
                        }

                        val duplicado = grupos.any {
                            !it.grupo.equals(original.grupo, ignoreCase = true) &&
                                    it.grupo.equals(grupoLimpio, ignoreCase = true)
                        }
                        if (duplicado) {
                            errorEdicion = "Ya existe otro grupo llamado \"$grupoLimpio\"."
                            return@Button
                        }

                        val listaFinalProfesores = if (nuevoProfesorTexto.isNotBlank()) {
                            val extra = nuevoProfesorTexto.trim()
                            if (profesoresAsignados.any { it.equals(extra, ignoreCase = true) }) {
                                profesoresAsignados
                            } else {
                                profesoresAsignados + extra
                            }
                        } else {
                            profesoresAsignados
                        }

                        scope.launch {
                            guardandoEdicion = true
                            try {
                                onActualizarGrupo(
                                    original.grupo,
                                    GrupoLocal(
                                        grupo = grupoLimpio,
                                        profesores = listaFinalProfesores
                                    )
                                )
                                grupoEnEdicion = null
                                errorEdicion = null
                            } finally {
                                guardandoEdicion = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = azulOscuro)
                ) {
                    Text(
                        text = if (guardandoEdicion) "Guardando..." else "Guardar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(enabled = !guardandoEdicion, onClick = cerrarEditor) {
                    Text("Cancelar", color = Color(0xFF64748B))
                }
            }
        )
    }
}