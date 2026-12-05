package com.agnr.seguimientoacademico.tutores

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agnr.seguimientoacademico.AlumnoLocal
import com.agnr.seguimientoacademico.BarraSuperiorPantalla
import com.agnr.seguimientoacademico.UsuarioLocal
import com.agnr.seguimientoacademico.data.local.CalificacionEntidad
import com.agnr.seguimientoacademico.data.local.RecadoGrupalEntidad
import com.agnr.seguimientoacademico.data.local.ReporteActividadEntidad
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeMx = Locale("es", "MX")

private fun formatearFechaMillis(millis: Long): String {
    if (millis <= 0L) return ""
    val formato = SimpleDateFormat("dd MMM yyyy", localeMx)
    return formato.format(Date(millis))
}

private fun resolverAlumnoTutor(
    usuario: UsuarioLocal?,
    alumnos: List<AlumnoLocal>
): AlumnoLocal? {
    if (alumnos.isEmpty()) return null
    val claveUsuario = usuario?.usuario?.trim().orEmpty()
    val nombreUsuario = usuario?.nombre?.trim().orEmpty()

    return alumnos.firstOrNull { alumno ->
        val correo = alumno.correoTutor.trim()
        correo.isNotBlank() && (
                (claveUsuario.isNotEmpty() && correo.contains(claveUsuario, ignoreCase = true)) ||
                        (nombreUsuario.isNotEmpty() && correo.contains(nombreUsuario, ignoreCase = true))
                )
    } ?: alumnos.firstOrNull()
}

@Composable
fun PantallaTutorReportes(
    usuario: UsuarioLocal? = null,
    alumnos: List<AlumnoLocal> = emptyList(),
    reportes: List<ReporteActividadEntidad> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)

    val alumnoTutor = remember(usuario, alumnos) {
        resolverAlumnoTutor(usuario, alumnos)
    }

    val nombreAlumno = remember(alumnoTutor) {
        alumnoTutor?.let {
            listOf(it.nombres, it.apellidoPaterno, it.apellidoMaterno)
                .filter { parte -> parte.isNotBlank() }
                .joinToString(" ")
        }.orEmpty()
    }

    val encabezadoAlumno = remember(alumnoTutor, nombreAlumno, usuario?.nombre) {
        if (alumnoTutor != null) {
            val base = nombreAlumno.ifBlank { alumnoTutor.matricula }
            if (alumnoTutor.grado.isNotBlank()) "$base | ${alumnoTutor.grado}" else base
        } else {
            usuario?.nombre ?: "Alumno"
        }
    }

    val reportesFiltrados = remember(reportes, nombreAlumno) {
        val base = if (nombreAlumno.isBlank()) {
            reportes
        } else {
            reportes.filter {
                it.alumnoNombre.equals(nombreAlumno, ignoreCase = true) ||
                        it.alumnoNombre.contains(nombreAlumno, ignoreCase = true)
            }
        }
        base.distinctBy { rep ->
            "${rep.tipo.trim().lowercase()}|" +
                    "${rep.alumnoNombre.trim().lowercase()}|" +
                    "${rep.titulo.trim().lowercase()}|" +
                    "${rep.observaciones.trim().lowercase()}|" +
                    "${rep.fechaRegistro}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Reportes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = encabezadoAlumno,
            fontSize = 14.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        BarraSuperiorPantalla(
            tituloSeccion = "Reportes",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        if (reportesFiltrados.isEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Aún no hay reportes registrados en la base de datos.",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            reportesFiltrados.forEach { rep ->
                val fechaTexto = formatearFechaMillis(rep.fechaRegistro)
                val titulo = if (rep.titulo.isNotBlank()) "${rep.tipo} | ${rep.titulo}" else rep.tipo
                val subtitulo = listOf(fechaTexto, rep.alumnoNombre)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")

                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(titulo, fontWeight = FontWeight.Bold, color = azulOscuro, fontSize = 15.sp)
                        if (subtitulo.isNotBlank()) {
                            Text(subtitulo, fontSize = 12.sp, color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(rep.observaciones, fontSize = 14.sp, color = Color(0xFF1A202C))
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaTutorAnuncios(
    recados: List<RecadoGrupalEntidad> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    var filtro by remember { mutableStateOf("") }

    val anunciosFiltrados = remember(recados, filtro) {
        val termino = filtro.trim()
        recados
            .distinctBy { recado ->
                "${recado.grupo.trim().lowercase()}|" +
                        "${recado.fechaEnvio}|" +
                        "${recado.asunto.trim().lowercase()}|" +
                        "${recado.mensaje.trim().lowercase()}"
            }
            .filter { recado ->
                if (termino.isBlank()) {
                    true
                } else {
                    val fechaTexto = formatearFechaMillis(recado.fechaEnvio)
                    recado.asunto.contains(termino, ignoreCase = true) ||
                            recado.grupo.contains(termino, ignoreCase = true) ||
                            recado.mensaje.contains(termino, ignoreCase = true) ||
                            fechaTexto.contains(termino, ignoreCase = true)
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Anuncios",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        BarraSuperiorPantalla(
            tituloSeccion = "Anuncios",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = filtro,
            onValueChange = { filtro = it },
            placeholder = { Text("Buscar o filtrar por tipo de anuncio", color = Color(0xFF8A94A6)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (anunciosFiltrados.isEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No hay anuncios registrados en la base de datos.",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            anunciosFiltrados.forEach { recado ->
                val fechaTexto = formatearFechaMillis(recado.fechaEnvio)
                val encabezado = listOf(fechaTexto, recado.grupo)
                    .filter { it.isNotBlank() }
                    .joinToString(" | ")

                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (encabezado.isNotBlank()) {
                            Text(encabezado, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = azulOscuro)
                        }
                        Text(recado.asunto, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(recado.mensaje, fontSize = 14.sp, color = Color(0xFF475569))
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaTutorCalificaciones(
    usuario: UsuarioLocal? = null,
    alumnos: List<AlumnoLocal> = emptyList(),
    calificaciones: List<CalificacionEntidad> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)

    val alumnoTutor = remember(usuario, alumnos) {
        resolverAlumnoTutor(usuario, alumnos)
    }

    val calificacionesAlumno = remember(calificaciones, alumnoTutor) {
        val filtradas = if (alumnoTutor != null) {
            calificaciones.filter { it.matriculaAlumno == alumnoTutor.matricula }
        } else {
            calificaciones
        }
        filtradas
            .filter { it.nota.isNotBlank() }
            .distinctBy { "${it.matriculaAlumno}|${it.parcial}|${it.grupo}|${it.nota}" }
    }

    val notasNumericas = remember(calificacionesAlumno) {
        calificacionesAlumno.mapNotNull { it.nota.replace(",", ".").toDoubleOrNull() }
    }

    val promedioGeneralTexto = remember(notasNumericas) {
        if (notasNumericas.isEmpty()) "-"
        else String.format(localeMx, "%.1f", notasNumericas.average())
    }

    val filasPorParcial = remember(calificacionesAlumno) {
        calificacionesAlumno
            .groupBy { it.parcial.ifBlank { "General" } }
            .toSortedMap()
    }

    val encabezadoAlumno = remember(alumnoTutor, usuario?.nombre) {
        if (alumnoTutor != null) {
            val nombre = listOf(alumnoTutor.nombres, alumnoTutor.apellidoPaterno, alumnoTutor.apellidoMaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { alumnoTutor.matricula }
            if (alumnoTutor.grado.isNotBlank()) "$nombre | ${alumnoTutor.grado}" else nombre
        } else {
            usuario?.nombre ?: "Alumno"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Calificaciones",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = encabezadoAlumno,
            fontSize = 14.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        BarraSuperiorPantalla(
            tituloSeccion = "Calificaciones",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Text("Promedio General:", fontSize = 14.sp, color = Color(0xFF64748B))
                Text(promedioGeneralTexto, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = azulOscuro)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (filasPorParcial.isEmpty()) {
                    Text(
                        text = "Aún no hay calificaciones registradas en la base de datos.",
                        fontSize = 14.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Periodo", fontWeight = FontWeight.Bold, color = azulOscuro, modifier = Modifier.weight(1.4f))
                        Text("Grupo", fontWeight = FontWeight.Bold, color = azulOscuro, modifier = Modifier.weight(1f))
                        Text("Nota", fontWeight = FontWeight.Bold, color = azulOscuro, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()

                    filasPorParcial.forEach { (parcial, registros) ->
                        registros.forEach { reg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(parcial, fontWeight = FontWeight.Bold, color = Color(0xFF1A202C), modifier = Modifier.weight(1.4f))
                                Text(reg.grupo, color = Color(0xFF334155), modifier = Modifier.weight(1f))
                                Text(reg.nota, color = Color(0xFF334155), modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }
        }
    }
}