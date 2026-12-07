package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agnr.seguimientoacademico.GrupoLocal
import com.agnr.seguimientoacademico.ProfesorLocal
import com.agnr.seguimientoacademico.UsuarioLocal
import java.text.Normalizer

private val FondoPantalla = Color(0xFFF0F4F8)
private val AzulMarino = Color(0xFF284361)
private val AzulGrupoBg = Color(0xFFE3EEF8)
private val AmarilloCremaBg = Color(0xFFFEF7DC)
private val AmarilloIcono = Color(0xFFE5B526)

private val GrisChip = Color(0xFFEBF0F5)
private val TextoOscuro = Color(0xFF1E293B)
private val TextoSecundario = Color(0xFF64748B)

data class GrupoProfesor(
    val id: String,
    val nombre: String,
    val materia: String
)

enum class RutaProfesor {
    INICIO,
    ASISTENCIA,
    CALIFICACIONES,
    RECADO_GRUPAL,
    REPORTE_ACTIVIDAD,
    ANUNCIOS,
    JUNTAS_TUTORES,
    CITAS_PENDIENTES
}

private fun String.normalizarTexto(): String =
    Normalizer.normalize(trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .replace(Regex("\\s+"), " ")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProfesorInicio(
    usuario: UsuarioLocal?,
    profesores: List<ProfesorLocal> = emptyList(),
    grupos: List<GrupoLocal> = emptyList(),
    onNavegar: (RutaProfesor) -> Unit,
    onGrupoClick: (GrupoProfesor) -> Unit,
    onAbrirMenu: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val nombreMostrado = usuario?.nombre?.takeIf { it.isNotBlank() }
        ?: usuario?.usuario?.takeIf { it.isNotBlank() }
        ?: "Laura Ramírez"

    val profesorEncontrado = remember(nombreMostrado, usuario?.usuario, profesores) {
        val claveUsuario = usuario?.usuario?.trim().orEmpty()
        val nombreNorm = nombreMostrado.normalizarTexto()
        val claveNorm = claveUsuario.normalizarTexto()

        profesores.find { prof ->
            val nombreCompleto = listOf(prof.nombres, prof.apellidoPaterno, prof.apellidoMaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .normalizarTexto()
            val nombreCorto = listOf(prof.nombres, prof.apellidoPaterno)
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .normalizarTexto()
            val nombresNorm = prof.nombres.normalizarTexto()

            nombreNorm == nombreCompleto ||
                    nombreNorm == nombreCorto ||
                    (nombresNorm.isNotBlank() && nombreNorm == nombresNorm) ||
                    (claveNorm.isNotBlank() && (
                            prof.numeroEmpleado.normalizarTexto() == claveNorm ||
                                    prof.correo.normalizarTexto() == claveNorm
                            ))
        }
    }

    val especialidad = profesorEncontrado?.materias
        ?.substringBefore(",")
        ?.trim()
        ?.ifBlank { "General" }
        ?: "Matemáticas"

    val idUsuario = usuario?.usuario?.trim()?.uppercase()?.ifBlank { "MAESTRO1" } ?: "MAESTRO1"
    val numEmpleado = profesorEncontrado?.numeroEmpleado?.ifBlank { "EMP-101" } ?: "EMP-101"
    val institucion = "INST001"

    val gruposAsignados = remember(
        nombreMostrado,
        usuario?.usuario,
        profesorEncontrado,
        especialidad,
        grupos
    ) {
        val candidatosIdentidad = listOfNotNull(
            nombreMostrado.takeIf { it.isNotBlank() },
            usuario?.usuario?.takeIf { it.isNotBlank() },
            profesorEncontrado?.numeroEmpleado?.takeIf { it.isNotBlank() },
            profesorEncontrado?.correo?.takeIf { it.isNotBlank() },
            profesorEncontrado?.let {
                listOf(it.nombres, it.apellidoPaterno, it.apellidoMaterno)
                    .filter { parte -> parte.isNotBlank() }
                    .joinToString(" ")
            }?.takeIf { it.isNotBlank() },
            profesorEncontrado?.let {
                listOf(it.nombres, it.apellidoPaterno)
                    .filter { parte -> parte.isNotBlank() }
                    .joinToString(" ")
            }?.takeIf { it.isNotBlank() }
        ).map { it.normalizarTexto() }
            .filter { it.isNotBlank() }
            .distinct()

        val filtrados = grupos.filter { grupoLocal ->
            grupoLocal.profesores.any { asignado ->
                val asignadoNorm = asignado.normalizarTexto()
                asignadoNorm.isNotBlank() && candidatosIdentidad.any { ref ->
                    asignadoNorm == ref ||
                            asignadoNorm.contains(ref) ||
                            ref.contains(asignadoNorm)
                }
            }
        }

        filtrados
            .distinctBy { it.grupo.normalizarTexto() }
            .mapIndexed { index, grupoLocal ->
                val codigoLimpio = grupoLocal.grupo.trim()
                val etiquetaGrupo = if (codigoLimpio.startsWith("Grupo", ignoreCase = true)) {
                    codigoLimpio
                } else {
                    "Grupo $codigoLimpio"
                }
                GrupoProfesor(
                    id = codigoLimpio.ifBlank { (index + 1).toString() },
                    nombre = etiquetaGrupo,
                    materia = especialidad
                )
            }
    }

    var menuPerfilExpandido by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = FondoPantalla,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onAbrirMenu) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Abrir menú",
                            tint = TextoOscuro
                        )
                    }
                },
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tablero del Profesor",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoOscuro
                        )
                    }
                },
                actions = {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(AzulGrupoBg)
                                .clickable { menuPerfilExpandido = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Perfil",
                                tint = AzulMarino,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuPerfilExpandido,
                            onDismissRequest = { menuPerfilExpandido = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Cerrar sesión") },
                                onClick = {
                                    menuPerfilExpandido = false
                                    onCerrarSesion()
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { onNavegar(RutaProfesor.ANUNCIOS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notificaciones",
                            tint = AzulMarino,
                            modifier = Modifier.size(24.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = 6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE11D48))
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaDetallesProfesor(
                nombreProfesor = nombreMostrado,
                especialidad = especialidad,
                idUsuario = idUsuario,
                numEmpleado = numEmpleado,
                institucion = institucion
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaGrupos(
                    modifier = Modifier.weight(1f),
                    grupos = gruposAsignados,
                    onGrupoClick = onGrupoClick
                )
                TarjetaAccionesRapidas(
                    modifier = Modifier.weight(1f),
                    onAsistenciaClick = { onNavegar(RutaProfesor.ASISTENCIA) },
                    onCalificacionesClick = { onNavegar(RutaProfesor.CALIFICACIONES) },
                    onRecadoGrupalClick = { onNavegar(RutaProfesor.RECADO_GRUPAL) },
                    onReporteActividadClick = { onNavegar(RutaProfesor.REPORTE_ACTIVIDAD) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaNotificaciones(
                    modifier = Modifier.weight(1f),
                    onAnunciosClick = { onNavegar(RutaProfesor.ANUNCIOS) }
                )
                TarjetaReuniones(
                    modifier = Modifier.weight(1f),
                    onJuntasClick = { onNavegar(RutaProfesor.JUNTAS_TUTORES) },
                    onCitasClick = { onNavegar(RutaProfesor.CITAS_PENDIENTES) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaDetallesProfesor(
    nombreProfesor: String,
    especialidad: String,
    idUsuario: String,
    numEmpleado: String,
    institucion: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC))
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Detalles de Profesor",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoOscuro
                )
            }
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Profesor: $nombreProfesor",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoOscuro
                    )
                    Text(
                        text = "Especialidad: $especialidad",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextoOscuro
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ChipDato(etiqueta = "ID Usuario:", valor = idUsuario)
                        ChipDato(etiqueta = "N° Empleado:", valor = numEmpleado)
                    }
                }

                Box(
                    modifier = Modifier
                        .height(74.dp)
                        .width(1.dp)
                        .background(Color(0xFFE2E8F0))
                )

                Column(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .width(96.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Institución: $institucion",
                        fontSize = 10.sp,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(GrisChip)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "$etiqueta ", fontSize = 10.sp, color = TextoSecundario)
        Text(text = valor, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    }
}

@Composable
private fun TarjetaGrupos(
    modifier: Modifier = Modifier,
    grupos: List<GrupoProfesor>,
    onGrupoClick: (GrupoProfesor) -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountBalance,
                    contentDescription = null,
                    tint = AzulMarino,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Grupos",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }

            if (grupos.isEmpty()) {
                Text(
                    text = "Sin grupos asignados aún.",
                    fontSize = 12.sp,
                    color = TextoSecundario,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                grupos.forEach { grupo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AzulGrupoBg)
                            .clickable { onGrupoClick(grupo) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = grupo.nombre,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextoOscuro
                            )
                            Text(
                                text = "(${grupo.materia})",
                                fontSize = 11.sp,
                                color = TextoSecundario
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Ver grupo",
                            tint = AzulMarino,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaAccionesRapidas(
    modifier: Modifier = Modifier,
    onAsistenciaClick: () -> Unit,
    onCalificacionesClick: () -> Unit,
    onRecadoGrupalClick: () -> Unit,
    onReporteActividadClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(AzulMarino),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Acciones Rápidas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BotonAccionCircular(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.CheckCircle,
                    texto = "Asistencia",
                    onClick = onAsistenciaClick
                )
                BotonAccionCircular(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.EditNote,
                    texto = "Registrar\nCalificaciones",
                    onClick = onCalificacionesClick
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BotonAccionCircular(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.Email,
                    texto = "Recado\nGrupal",
                    onClick = onRecadoGrupalClick
                )
                BotonAccionCircular(
                    modifier = Modifier.weight(1f),
                    icono = Icons.Default.Assessment,
                    texto = "Reporte\nActividad",
                    onClick = onReporteActividadClick
                )
            }
        }
    }
}

@Composable
private fun BotonAccionCircular(
    modifier: Modifier = Modifier,
    icono: ImageVector,
    texto: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(AzulMarino),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = texto,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = texto,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center,
            color = TextoOscuro,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TarjetaNotificaciones(
    modifier: Modifier = Modifier,
    onAnunciosClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = AzulMarino,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Notificaciones y\nComunicación",
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }

            ItemCrema(
                icono = Icons.Default.Notifications,
                texto = "Anuncios Generales",
                onClick = onAnunciosClick
            )
        }
    }
}

@Composable
private fun TarjetaReuniones(
    modifier: Modifier = Modifier,
    onJuntasClick: () -> Unit,
    onCitasClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = AzulMarino,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reuniones",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            ItemCrema(
                icono = Icons.Default.CalendarMonth,
                texto = "Juntas de Tutores",
                onClick = onJuntasClick
            )
            ItemCrema(
                icono = Icons.Default.DateRange,
                texto = "Citas Pendientes",
                onClick = onCitasClick
            )
        }
    }
}

@Composable
private fun ItemCrema(
    icono: ImageVector,
    texto: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AmarilloCremaBg)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = AmarilloIcono,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = texto,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TextoOscuro
        )
    }
}