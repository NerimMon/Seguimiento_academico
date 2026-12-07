package com.agnr.seguimientoacademico

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class RutaPantalla {
    LOGIN,
    PROXIMAMENTE,
    AVISOS,
    MENU,
    REGISTRAR_PROFESOR,
    REGISTRAR_TUTOR,
    REGISTRAR_ALUMNO,
    REGISTRAR_GRUPO,
    NUEVO_ANUNCIO,
    LISTADO_ALUMNOS,
    LISTADO_PROFESORES,
    LISTADO_GRUPOS
}

private data class OpcionMenuDirector(
    val titulo: String,
    val subtitulo: String,
    val destino: RutaPantalla
)

private fun iconoParaRuta(ruta: RutaPantalla): ImageVector = when (ruta) {
    RutaPantalla.REGISTRAR_PROFESOR -> Icons.Outlined.PersonAdd
    RutaPantalla.REGISTRAR_ALUMNO -> Icons.Outlined.School
    RutaPantalla.REGISTRAR_TUTOR -> Icons.Outlined.GroupAdd
    RutaPantalla.REGISTRAR_GRUPO -> Icons.Outlined.Groups
    RutaPantalla.NUEVO_ANUNCIO -> Icons.Outlined.Campaign
    RutaPantalla.AVISOS -> Icons.Outlined.EventNote
    RutaPantalla.LISTADO_ALUMNOS,
    RutaPantalla.LISTADO_PROFESORES,
    RutaPantalla.LISTADO_GRUPOS -> Icons.AutoMirrored.Filled.FormatListBulleted
    else -> Icons.AutoMirrored.Filled.FormatListBulleted
}

@Composable
fun Pantalla3Menu(
    nombreDirector: String = "Director",
    onNavegar: (RutaPantalla) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val azulMedio = Color(0xFF2563EB)
    val azulClaro = Color(0xFFDCE6F1)
    val textoPrincipal = Color(0xFF1A202C)
    val textoSecundario = Color(0xFF64748B)
    val bordeTarjeta = Color(0xFFE2E8F0)

    val accionesPrincipales = listOf(
        OpcionMenuDirector(
            titulo = "Registrar profesor",
            subtitulo = "Alta de docentes y materias",
            destino = RutaPantalla.REGISTRAR_PROFESOR
        ),
        OpcionMenuDirector(
            titulo = "Registrar Alumno",
            subtitulo = "Matrícula, grado y tutor",
            destino = RutaPantalla.REGISTRAR_ALUMNO
        ),
        OpcionMenuDirector(
            titulo = "Registrar Tutores",
            subtitulo = "Contacto y alumnos asignados",
            destino = RutaPantalla.REGISTRAR_TUTOR
        ),
        OpcionMenuDirector(
            titulo = "Registrar grupo",
            subtitulo = "Grupos y docentes a cargo",
            destino = RutaPantalla.REGISTRAR_GRUPO
        ),
        OpcionMenuDirector(
            titulo = "Publicar anuncio",
            subtitulo = "Comunicados generales",
            destino = RutaPantalla.NUEVO_ANUNCIO
        ),
        OpcionMenuDirector(
            titulo = "Ver actividades",
            subtitulo = "Avisos y novedades",
            destino = RutaPantalla.AVISOS
        )
    )

    val listadosConsulta = listOf(
        OpcionMenuDirector(
            titulo = "Listado alumnos",
            subtitulo = "Consulta de matrículas",
            destino = RutaPantalla.LISTADO_ALUMNOS
        ),
        OpcionMenuDirector(
            titulo = "Listado profesores",
            subtitulo = "Plantilla y correos",
            destino = RutaPantalla.LISTADO_PROFESORES
        ),
        OpcionMenuDirector(
            titulo = "Listado grupos",
            subtitulo = "Grupos activos",
            destino = RutaPantalla.LISTADO_GRUPOS
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Menu",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = azulOscuro),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Text(
                        text = nombreDirector.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel de dirección",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFBFDBFE)
                    )
                    Text(
                        text = nombreDirector.ifBlank { "Director" },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
        ) {
            item(
                key = "header_acciones",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Text(
                    text = "Gestión y difusión",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = textoSecundario,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
            }

            items(accionesPrincipales, key = { it.destino.name }) { opcion ->
                TarjetaCuadriculaMenu(
                    opcion = opcion,
                    azulOscuro = azulOscuro,
                    azulClaro = azulClaro,
                    textoPrincipal = textoPrincipal,
                    textoSecundario = textoSecundario,
                    bordeTarjeta = bordeTarjeta,
                    onClick = { onNavegar(opcion.destino) }
                )
            }

            item(
                key = "header_listados",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                Text(
                    text = "Directorios y consultas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = azulMedio,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 2.dp)
                )
            }

            items(listadosConsulta, key = { it.destino.name }) { opcion ->
                TarjetaCuadriculaMenu(
                    opcion = opcion,
                    azulOscuro = azulOscuro,
                    azulClaro = azulClaro,
                    textoPrincipal = textoPrincipal,
                    textoSecundario = textoSecundario,
                    bordeTarjeta = bordeTarjeta,
                    onClick = { onNavegar(opcion.destino) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaCuadriculaMenu(
    opcion: OpcionMenuDirector,
    azulOscuro: Color,
    azulClaro: Color,
    textoPrincipal: Color,
    textoSecundario: Color,
    bordeTarjeta: Color,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, bordeTarjeta),
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(azulClaro)
            ) {
                Icon(
                    imageVector = iconoParaRuta(opcion.destino),
                    contentDescription = null,
                    tint = azulOscuro,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = opcion.titulo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textoPrincipal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = opcion.subtitulo,
                fontSize = 11.sp,
                color = textoSecundario,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 14.sp,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}