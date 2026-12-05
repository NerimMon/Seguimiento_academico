package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agnr.seguimientoacademico.AlumnoLocal
import com.agnr.seguimientoacademico.GrupoLocal
import kotlinx.coroutines.launch

private val FondoPantalla = Color(0xFFF0F4F8)
private val AzulMarino = Color(0xFF284361)
private val TextoOscuro = Color(0xFF1E293B)
private val TextoSecundario = Color(0xFF64748B)

private fun normalizarGrupoCalif(valor: String): String =
    valor.removePrefix("Grupo ")
        .replace("°", "")
        .replace(" ", "")
        .trim()
        .uppercase()

private fun esEntradaNotaValida(texto: String): Boolean {
    if (texto.length > 5) return false
    var separadores = 0
    for (c in texto) {
        when {
            c.isDigit() -> Unit
            c == '.' || c == ',' -> {
                separadores++
                if (separadores > 1) return false
            }
            else -> return false
        }
    }
    return true
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProfesorCalificaciones(
    grupos: List<GrupoLocal> = emptyList(),
    alumnos: List<AlumnoLocal> = emptyList(),
    grupoInicialNombre: String? = null,
    onCargarCalificaciones: suspend (String, String) -> Map<String, String> = { _, _ -> emptyMap() },
    onGuardarCalificaciones: suspend (String, String, Map<String, String>) -> Unit = { _, _, _ -> },
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    val gruposDisponibles = remember(grupos) {
        grupos.map { it.grupo.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .ifEmpty { listOf("3A", "4B") }
    }
    val parciales = listOf("Parcial 1", "Parcial 2", "Parcial 3")

    var grupoSeleccionado by remember(gruposDisponibles, grupoInicialNombre) {
        mutableStateOf(
            grupoInicialNombre?.let { nombre ->
                val limpio = nombre.removePrefix("Grupo ").trim()
                gruposDisponibles.firstOrNull {
                    normalizarGrupoCalif(it) == normalizarGrupoCalif(limpio)
                } ?: limpio.takeIf { it.isNotEmpty() }
            } ?: gruposDisponibles.first()
        )
    }
    var parcialSeleccionado by remember { mutableStateOf(parciales.first()) }
    var mensajeGuardado by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    val alumnosGrupo = remember(grupoSeleccionado, alumnos) {
        val objetivo = normalizarGrupoCalif(grupoSeleccionado)
        alumnos.filter { normalizarGrupoCalif(it.grado) == objetivo }
    }

    val notas = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(grupoSeleccionado, parcialSeleccionado, alumnosGrupo) {
        mensajeGuardado = false
        notas.clear()
        val guardadas = onCargarCalificaciones(grupoSeleccionado, parcialSeleccionado)
        alumnosGrupo.forEach { alumno ->
            notas[alumno.matricula] = guardadas[alumno.matricula] ?: "9.0"
        }
    }

    Scaffold(
        containerColor = FondoPantalla,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = TextoOscuro)
                    }
                },
                title = {
                    Text(
                        text = "Registrar Calificaciones",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                },
                actions = {
                    IconButton(onClick = onAbrirMenu) {
                        Icon(Icons.Default.Menu, "Menú", tint = TextoOscuro)
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 6.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (mensajeGuardado) {
                        Text(
                            text = "Calificaciones de $parcialSeleccionado ($grupoSeleccionado) guardadas.",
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
                                        alumno.matricula to (notas[alumno.matricula]?.trim().orEmpty())
                                    }
                                    onGuardarCalificaciones(
                                        grupoSeleccionado,
                                        parcialSeleccionado,
                                        mapaAEnviar
                                    )
                                    mensajeGuardado = true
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
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (guardando) "Guardando..." else "Guardar Calificaciones",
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
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Grupo y Periodo · Grupo $grupoSeleccionado",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(gruposDisponibles, key = { it }) { g ->
                            FilterChip(
                                selected = g == grupoSeleccionado,
                                onClick = {
                                    grupoSeleccionado = g
                                    mensajeGuardado = false
                                },
                                label = { Text("Grupo $g") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AzulMarino,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(parciales, key = { it }) { p ->
                            FilterChip(
                                selected = p == parcialSeleccionado,
                                onClick = {
                                    parcialSeleccionado = p
                                    mensajeGuardado = false
                                },
                                label = { Text(p) },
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
                    item(key = "sin_alumnos_calif_$grupoSeleccionado") {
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
                        val valorNota = notas[alumno.matricula] ?: ""
                        val nombreCompleto = listOf(
                            alumno.nombres,
                            alumno.apellidoPaterno,
                            alumno.apellidoMaterno
                        ).filter { it.isNotBlank() }.joinToString(" ").ifBlank { alumno.matricula }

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
                                        text = nombreCompleto,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoOscuro
                                    )
                                    Text(
                                        text = "Matrícula: ${alumno.matricula} · Grupo ${alumno.grado}",
                                        fontSize = 12.sp,
                                        color = TextoSecundario
                                    )
                                }

                                OutlinedTextField(
                                    value = valorNota,
                                    onValueChange = { nuevo ->
                                        if (esEntradaNotaValida(nuevo)) {
                                            notas[alumno.matricula] = nuevo
                                            mensajeGuardado = false
                                        }
                                    },
                                    singleLine = true,
                                    label = { Text("Nota") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.width(96.dp),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}