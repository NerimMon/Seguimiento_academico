package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
                            Text(
                                text = "Grupo: ${itemGrupo.grupo}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = azulOscuro
                            )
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
}