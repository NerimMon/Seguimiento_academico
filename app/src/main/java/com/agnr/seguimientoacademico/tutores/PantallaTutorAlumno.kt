package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

private fun calcularEdadTexto(fechaNacimiento: String): String {
    val limpia = fechaNacimiento.trim()
    if (limpia.isBlank()) return "No registrada"

    val formatos = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("d/M/yyyy")
    )

    for (formato in formatos) {
        try {
            val fecha = LocalDate.parse(limpia, formato)
            val hoy = LocalDate.now()
            if (!fecha.isAfter(hoy)) {
                val años = Period.between(fecha, hoy).years
                return "$años años"
            }
        } catch (_: Exception) {
            // Intenta siguiente formato
        }
    }
    return limpia
}

@Composable
fun PantallaTutorAlumno(
    usuario: UsuarioLocal? = null,
    alumnos: List<AlumnoLocal> = emptyList(),
    profesores: List<ProfesorLocal> = emptyList(),
    grupos: List<GrupoLocal> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)

    val alumnoActual = remember(alumnos, usuario?.usuario, usuario?.nombre) {
        val claveUsuario = usuario?.usuario?.trim().orEmpty()
        val nombreUsuario = usuario?.nombre?.trim().orEmpty()

        alumnos.firstOrNull { alumno ->
            val correo = alumno.correoTutor.trim()
            correo.isNotBlank() && (
                    (claveUsuario.isNotBlank() && correo.contains(claveUsuario, ignoreCase = true)) ||
                            (nombreUsuario.isNotBlank() && correo.contains(nombreUsuario, ignoreCase = true))
                    )
        } ?: alumnos.firstOrNull()
    }

    val nombreCompletoAlumno = remember(alumnoActual) {
        alumnoActual?.let {
            listOf(it.nombres, it.apellidoPaterno, it.apellidoMaterno)
                .filter { parte -> parte.isNotBlank() }
                .joinToString(" ")
        }.orEmpty().ifBlank { "Alumno sin asignar" }
    }

    val grupoAlumno = remember(alumnoActual, grupos) {
        alumnoActual?.grado?.takeIf { it.isNotBlank() }
            ?: grupos.firstOrNull()?.grupo
            ?: "Sin grupo"
    }

    val edadTexto = remember(alumnoActual?.fechaNacimiento) {
        calcularEdadTexto(alumnoActual?.fechaNacimiento.orEmpty())
    }

    val profesoresDelGrupo = remember(profesores, grupos, grupoAlumno) {
        val grupoMatch = grupos.firstOrNull { it.grupo.equals(grupoAlumno, ignoreCase = true) }
        val nombresConocidos = profesores.map { prof ->
            val nombre = listOf(prof.nombres, prof.apellidoPaterno, prof.apellidoMaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { prof.numeroEmpleado }
            nombre to prof
        }

        if (grupoMatch != null && grupoMatch.profesores.isNotEmpty()) {
            grupoMatch.profesores.map { refProf ->
                val encontrada = nombresConocidos.firstOrNull { (nombre, prof) ->
                    nombre.equals(refProf, ignoreCase = true) ||
                            prof.numeroEmpleado.equals(refProf, ignoreCase = true)
                }
                if (encontrada != null) {
                    val (nombre, prof) = encontrada
                    val materia = prof.materias.ifBlank { "General" }
                    "$nombre — $materia"
                } else {
                    refProf
                }
            }
        } else {
            nombresConocidos.map { (nombre, prof) ->
                val materia = prof.materias.ifBlank { "General" }
                "$nombre — $materia"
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
            text = "Información del Alumno",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = nombreCompletoAlumno,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Edad: $edadTexto | Grupo: $grupoAlumno | Turno: Matutino",
            fontSize = 13.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        BarraSuperiorPantalla(
            tituloSeccion = "Alumno",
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
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tarjeta de Datos del Alumno",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = azulOscuro
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Nombre completo: $nombreCompletoAlumno", color = Color(0xFF1A202C))
                Text(
                    text = "Matrícula: ${alumnoActual?.matricula?.ifBlank { "No registrada" } ?: "No registrada"}",
                    color = Color(0xFF475569)
                )
                Text("Edad: $edadTexto", color = Color(0xFF475569))
                Text("Grupo: $grupoAlumno", color = Color(0xFF475569))
                Text("Turno: Matutino", color = Color(0xFF475569))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tarjeta de Información de Grado, Horario y Profesores",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = azulOscuro
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Grupo / Grado: $grupoAlumno", color = Color(0xFF1A202C))
                Text("Horario: Lunes a Viernes 8:00 AM - 1:00 PM", color = Color(0xFF475569))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Profesores asignados:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A202C)
                )
                if (profesoresDelGrupo.isEmpty()) {
                    Text(
                        text = "Sin profesores registrados aún.",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B)
                    )
                } else {
                    profesoresDelGrupo.forEach { detalleProf ->
                        Text(
                            text = "• $detalleProf",
                            fontSize = 13.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tarjeta de Información de Salud",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = azulOscuro
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Alergias: Sin registro médico", color = Color(0xFF1A202C))
                Text("Estatura: Sin registro médico", color = Color(0xFF475569))
            }
        }
    }
}