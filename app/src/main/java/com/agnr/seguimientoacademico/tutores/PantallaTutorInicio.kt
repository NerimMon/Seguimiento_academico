package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class RutaTutor {
    INICIO,
    ALUMNO,
    PROFESORES,
    DETALLE_PROFESOR,
    SOLICITUD_ASESORIA,
    SOLICITUD_REUNION,
    REPORTES,
    ANUNCIOS,
    CALIFICACIONES
}

data class ProfesorTutorInfo(
    val nombre: String,
    val materia: String,
    val grupo: String,
    val turno: String
)

@Composable
fun PantallaTutorInicio(
    usuario: UsuarioLocal?,
    alumnos: List<AlumnoLocal> = emptyList(),
    profesores: List<ProfesorLocal> = emptyList(),
    grupos: List<GrupoLocal> = emptyList(),
    onSeleccionarProfesor: (ProfesorTutorInfo) -> Unit = {},
    onNavegar: (RutaTutor) -> Unit,
    onAbrirMenu: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val azulClaro = Color(0xFFDCE6F1)

    val alumnoPrincipal = remember(alumnos, usuario?.usuario, usuario?.nombre) {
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

    val grupoPrincipal = remember(alumnoPrincipal, grupos) {
        alumnoPrincipal?.grado?.takeIf { it.isNotBlank() }
            ?: grupos.firstOrNull()?.grupo
            ?: ""
    }

    val profesoresBD = remember(profesores, grupos, grupoPrincipal) {
        profesores.map { prof ->
            val nombreCompleto = listOf(prof.nombres, prof.apellidoPaterno, prof.apellidoMaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { prof.numeroEmpleado }

            val grupoAsignado = grupos.firstOrNull { g ->
                g.profesores.any {
                    it.equals(nombreCompleto, ignoreCase = true) ||
                            it.equals(prof.numeroEmpleado, ignoreCase = true)
                }
            }?.grupo ?: grupoPrincipal

            ProfesorTutorInfo(
                nombre = nombreCompleto,
                materia = prof.materias.ifBlank { "General" },
                grupo = grupoAsignado,
                turno = "Matutino"
            )
        }
    }

    val tituloSubseccion = remember(alumnoPrincipal, grupoPrincipal) {
        val nombreAlumno = alumnoPrincipal?.let {
            listOf(it.nombres, it.apellidoPaterno, it.apellidoMaterno)
                .filter { parte -> parte.isNotBlank() }
                .joinToString(" ")
        }.orEmpty()

        when {
            nombreAlumno.isNotBlank() && grupoPrincipal.isNotBlank() -> "$nombreAlumno | $grupoPrincipal"
            nombreAlumno.isNotBlank() -> nombreAlumno
            grupoPrincipal.isNotBlank() -> "Grupo $grupoPrincipal"
            else -> "Sin alumno registrado"
        }
    }

    val secciones = listOf(
        "Información del Alumno" to RutaTutor.ALUMNO,
        "Profesores" to RutaTutor.PROFESORES,
        "Reportes" to RutaTutor.REPORTES,
        "Anuncios" to RutaTutor.ANUNCIOS,
        "Calificaciones" to RutaTutor.CALIFICACIONES
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Tutor",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A202C),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = usuario?.nombre ?: "Padre de familia",
            fontSize = 15.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        BarraSuperiorPantalla(
            tituloSeccion = tituloSubseccion,
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onCerrarSesion
        )

        secciones.forEach { (titulo, destino) ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (destino == RutaTutor.PROFESORES && profesoresBD.isNotEmpty()) {
                            onSeleccionarProfesor(profesoresBD.first())
                        }
                        onNavegar(destino)
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = null,
                        tint = azulOscuro,
                        modifier = Modifier
                            .size(48.dp)
                            .background(azulClaro, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = titulo,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A202C),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}