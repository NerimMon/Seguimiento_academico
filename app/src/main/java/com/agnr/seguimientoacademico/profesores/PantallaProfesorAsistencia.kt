package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.agnr.seguimientoacademico.AlumnoLocal
import com.agnr.seguimientoacademico.GrupoLocal
import kotlinx.coroutines.launch
import java.time.LocalDate

private val FondoPantalla = Color(0xFFF0F4F8)
private val AzulMarino = Color(0xFF284361)
private val TextoOscuro = Color(0xFF1E293B)
private val TextoSecundario = Color(0xFF64748B)

enum class EstadoAsistencia(val etiqueta: String, val sigla: String, val color: Color) {
    PRESENTE("Presente", "P", Color(0xFF16A34A)),
    RETARDO("Retardo", "R", Color(0xFFD97706)),
    FALTA("Falta", "F", Color(0xFFDC2626)),
    JUSTIFICADO("Justificado", "J", Color(0xFF2563EB))
}

data class RegistroAsistenciaHistorial(
    val fecha: String,
    val matriculaAlumno: String,
    val estado: EstadoAsistencia
)

private fun normalizarGrupo(valor: String): String =
    valor.removePrefix("Grupo ")
        .replace("°", "")
        .replace(" ", "")
        .trim()
        .uppercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProfesorAsistencia(
    grupos: List<GrupoLocal> = emptyList(),
    alumnos: List<AlumnoLocal> = emptyList(),
    grupoInicialNombre: String? = null,
    onCargarAsistencia: suspend (String, String) -> Map<String, EstadoAsistencia> = { _, _ -> emptyMap() },
    onCargarHistorialAsistencia: suspend (String) -> List<RegistroAsistenciaHistorial> = { emptyList() },
    onGuardarAsistencia: suspend (String, String, Map<String, EstadoAsistencia>) -> Unit = { _, _, _ -> },
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val fechaActual = remember { LocalDate.now().toString() }

    val gruposDisponibles = remember(grupos) {
        grupos.map { it.grupo.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf("3A", "4B") }
    }

    var grupoSeleccionado by remember(gruposDisponibles, grupoInicialNombre) {
        mutableStateOf(
            grupoInicialNombre?.let { nombre ->
                val limpio = nombre.removePrefix("Grupo ").trim()
                gruposDisponibles.firstOrNull {
                    normalizarGrupo(it) == normalizarGrupo(limpio)
                } ?: limpio.takeIf { it.isNotEmpty() }
            } ?: gruposDisponibles.first()
        )
    }

    val alumnosGrupo = remember(grupoSeleccionado, alumnos) {
        val objetivo = normalizarGrupo(grupoSeleccionado)
        alumnos.filter { normalizarGrupo(it.grado) == objetivo }
    }

    val asistencias = remember { mutableStateMapOf<String, EstadoAsistencia>() }
    var historialRegistros by remember { mutableStateOf<List<RegistroAsistenciaHistorial>>(emptyList()) }
    var guardadoExitoso by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    suspend fun refrescarHistorial() {
        val raw = onCargarHistorialAsistencia(grupoSeleccionado)
        historialRegistros = raw
            .map { it.copy(fecha = it.fecha.trim(), matriculaAlumno = it.matriculaAlumno.trim()) }
            .associateBy { "${it.fecha}_${it.matriculaAlumno}" }
            .values
            .sortedWith(
                compareByDescending<RegistroAsistenciaHistorial> { it.fecha }
                    .thenBy { it.matriculaAlumno }
            )
    }

    LaunchedEffect(grupoSeleccionado, fechaActual, alumnosGrupo) {
        guardadoExitoso = false
        asistencias.clear()
        val guardadas = onCargarAsistencia(grupoSeleccionado, fechaActual)
        alumnosGrupo.forEach { alumno ->
            asistencias[alumno.matricula] = guardadas[alumno.matricula] ?: EstadoAsistencia.PRESENTE
        }
        refrescarHistorial()
    }

    val nombrePorMatricula = remember(alumnos) {
        alumnos.associate { alumno ->
            val nombreCompleto = listOf(alumno.nombres, alumno.apellidoPaterno, alumno.apellidoMaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { alumno.matricula }
            alumno.matricula.trim() to nombreCompleto
        }
    }

    val historialPorFecha = remember(historialRegistros) {
        historialRegistros
            .groupBy { it.fecha }
            .toSortedMap(compareByDescending { it })
    }

    Scaffold(
        containerColor = FondoPantalla,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = TextoOscuro
                        )
                    }
                },
                title = {
                    Text(
                        text = "Pase de Asistencia",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                },
                actions = {
                    IconButton(onClick = onAbrirMenu) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menú",
                            tint = TextoOscuro
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 6.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (guardadoExitoso) {
                        Text(
                            text = "Asistencia del grupo $grupoSeleccionado ($fechaActual) guardada.",
                            color = Color(0xFF16A34A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Button(
                        enabled = !guardando && alumnosGrupo.isNotEmpty(),
                        onClick = {
                            scope.launch {
                                guardando = true
                                try {
                                    val mapaAEnviar = alumnosGrupo.associate { alumno ->
                                        alumno.matricula to (asistencias[alumno.matricula] ?: EstadoAsistencia.PRESENTE)
                                    }
                                    onGuardarAsistencia(
                                        grupoSeleccionado,
                                        fechaActual,
                                        mapaAEnviar
                                    )
                                    refrescarHistorial()
                                    guardadoExitoso = true
                                } finally {
                                    guardando = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AzulMarino)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (guardando) "Guardando..." else "Guardar Asistencia",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Selecciona el Grupo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoSecundario
                        )
                        Text(
                            text = "Fecha: $fechaActual",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulMarino
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(gruposDisponibles, key = { it }) { grupo ->
                            val seleccionado = grupo == grupoSeleccionado
                            FilterChip(
                                selected = seleccionado,
                                onClick = {
                                    grupoSeleccionado = grupo
                                    guardadoExitoso = false
                                },
                                label = { Text("Grupo $grupo") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AzulMarino,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (alumnosGrupo.isEmpty()) {
                    item(key = "sin_alumnos_$grupoSeleccionado") {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Text(
                                text = "No hay alumnos registrados en el Grupo $grupoSeleccionado.",
                                fontSize = 13.sp,
                                color = TextoSecundario,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(
                        items = alumnosGrupo,
                        key = { "${it.matricula}_${it.nombres}_${it.apellidoPaterno}" }
                    ) { alumno ->
                        val estadoActual = asistencias[alumno.matricula] ?: EstadoAsistencia.PRESENTE
                        val nombreAlumno = listOf(alumno.nombres, alumno.apellidoPaterno, alumno.apellidoMaterno)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                            .ifBlank { alumno.matricula }

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nombreAlumno,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoOscuro
                                    )
                                    Text(
                                        text = "Matrícula: ${alumno.matricula}",
                                        fontSize = 12.sp,
                                        color = TextoSecundario
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EstadoAsistencia.entries.forEach { estado ->
                                        val activo = estadoActual == estado
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (activo) estado.color else Color(0xFFE2E8F0)
                                                )
                                                .clickable {
                                                    asistencias[alumno.matricula] = estado
                                                    guardadoExitoso = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = estado.sigla,
                                                color = if (activo) Color.White else TextoOscuro,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "historial_todos_los_dias") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Historial de Asistencias · Grupo $grupoSeleccionado",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoOscuro
                            )

                            if (historialPorFecha.isEmpty()) {
                                Text(
                                    text = "Aún no hay asistencias registradas para este grupo.",
                                    fontSize = 13.sp,
                                    color = TextoSecundario
                                )
                            } else {
                                historialPorFecha.forEach { (fecha, registrosDia) ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Fecha: $fecha",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AzulMarino
                                            )
                                            Text(
                                                text = EstadoAsistencia.entries.joinToString(" · ") { estado ->
                                                    val total = registrosDia.count { it.estado == estado }
                                                    "${estado.sigla}:$total"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextoSecundario
                                            )
                                        }

                                        registrosDia.forEach { reg ->
                                            val nombreAlumno = nombrePorMatricula[reg.matriculaAlumno]
                                                ?: reg.matriculaAlumno
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "$nombreAlumno (${reg.matriculaAlumno})",
                                                    fontSize = 13.sp,
                                                    color = TextoOscuro,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = reg.estado.etiqueta,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = reg.estado.color
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = Color(0xFFE2E8F0))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}