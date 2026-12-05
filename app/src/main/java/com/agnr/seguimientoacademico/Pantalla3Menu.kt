package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
    val azulClaro = Color(0xFFDCE6F1)

    val opciones = listOf(
        "Registrar profesor" to RutaPantalla.REGISTRAR_PROFESOR,
        "Registrar Alumno" to RutaPantalla.REGISTRAR_ALUMNO,
        "Registrar Tutores" to RutaPantalla.REGISTRAR_TUTOR,
        "Registrar grupo" to RutaPantalla.REGISTRAR_GRUPO,
        "Publicar anuncio general" to RutaPantalla.NUEVO_ANUNCIO,
        "Visualizar actividades" to RutaPantalla.AVISOS,
        "Listado de alumnos" to RutaPantalla.LISTADO_ALUMNOS,
        "Listado de profesores" to RutaPantalla.LISTADO_PROFESORES,
        "Listado de grupos" to RutaPantalla.LISTADO_GRUPOS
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

        if (nombreDirector.isNotBlank()) {
            Text(
                text = nombreDirector,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp, start = 4.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp)
        ) {
            items(opciones, key = { it.second.name }) { (titulo, destino) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavegar(destino) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Icon(
                            imageVector = iconoParaRuta(destino),
                            contentDescription = null,
                            tint = azulOscuro,
                            modifier = Modifier
                                .size(52.dp)
                                .background(azulClaro, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = titulo,
                            fontSize = 15.sp,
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
}