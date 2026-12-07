package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.agnr.seguimientoacademico.data.local.AvisoGeneralEntidad
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AvisoGeneralItem(
    val id: String,
    val titulo: String = "",
    val descripcion: String = "Descripcion",
    val fecha: String = ""
)

@Composable
fun Pantalla2Avisos(
    avisosIniciales: List<AvisoGeneralItem>? = null,
    avisosEntidad: List<AvisoGeneralEntidad> = emptyList(),
    esDirector: Boolean = false,
    onEliminarAviso: (AvisoGeneralEntidad) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "MX"))
    }

    val entidadesPorId = remember(avisosEntidad) {
        avisosEntidad.associateBy { it.id.toString() }
    }

    var avisoPendienteEliminar by remember { mutableStateOf<AvisoGeneralItem?>(null) }

    val listaAvisos: List<AvisoGeneralItem> = remember(avisosIniciales, avisosEntidad) {
        val base: List<AvisoGeneralItem> = when {
            avisosEntidad.isNotEmpty() -> avisosEntidad.map { entidad ->
                val fechaTexto = if (entidad.fechaPublicacion > 0L) {
                    formatoFecha.format(Date(entidad.fechaPublicacion))
                } else {
                    ""
                }
                val metaExtra = listOfNotNull(
                    entidad.destinatarios.takeIf { it.isNotBlank() }?.let { "Para: $it" },
                    fechaTexto.takeIf { it.isNotBlank() },
                    entidad.autor.takeIf { it.isNotBlank() }
                ).joinToString(" · ")

                AvisoGeneralItem(
                    id = entidad.id.toString(),
                    titulo = entidad.titulo.trim(),
                    descripcion = entidad.mensaje.trim().ifBlank { "Descripcion" },
                    fecha = metaExtra.trim()
                )
            }

            !avisosIniciales.isNullOrEmpty() -> avisosIniciales

            else -> listOf(
                AvisoGeneralItem(id = "aviso_1", descripcion = "Descripcion")
            )
        }

        base.distinctBy { item: AvisoGeneralItem ->
            "${item.titulo.lowercase()}|${item.descripcion.lowercase()}|${item.fecha.lowercase()}"
        }
    }

    avisoPendienteEliminar?.let { aviso ->
        AlertDialog(
            onDismissRequest = { avisoPendienteEliminar = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Eliminar aviso",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A202C)
                )
            },
            text = {
                val etiqueta = aviso.titulo.ifBlank { aviso.descripcion }
                Text(
                    text = "¿Deseas eliminar \"$etiqueta\"? Esta acción eliminará el aviso.",
                    color = Color(0xFF334155)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        entidadesPorId[aviso.id]?.let { entidad ->
                            onEliminarAviso(entidad)
                        }
                        avisoPendienteEliminar = null
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = Color(0xFFB91C1C),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { avisoPendienteEliminar = null }) {
                    Text(
                        text = "Cancelar",
                        color = Color(0xFF475569)
                    )
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Avisos",
            esCuestionario = false,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            itemsIndexed(
                items = listaAvisos,
                key = { index: Int, aviso: AvisoGeneralItem ->
                    aviso.id.ifBlank {
                        "aviso_${index}_${aviso.titulo.hashCode()}_${aviso.descripcion.hashCode()}"
                    }
                }
            ) { _: Int, aviso: AvisoGeneralItem ->
                val puedeBorrar = esDirector && entidadesPorId.containsKey(aviso.id)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (aviso.titulo.isNotBlank()) {
                                    Text(
                                        text = aviso.titulo,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A202C)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }

                                Text(
                                    text = aviso.descripcion.ifBlank { "Descripcion" },
                                    fontSize = 15.sp,
                                    color = Color(0xFF334155)
                                )
                            }

                            if (puedeBorrar) {
                                IconButton(
                                    onClick = { avisoPendienteEliminar = aviso },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Eliminar aviso",
                                        tint = Color(0xFFB91C1C),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (aviso.fecha.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aviso.fecha,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }
}