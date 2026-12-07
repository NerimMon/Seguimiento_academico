package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agnr.seguimientoacademico.AvisoGeneralItem
import com.agnr.seguimientoacademico.BarraSuperiorPantalla
import com.agnr.seguimientoacademico.data.local.AvisoGeneralEntidad
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PantallaProfesorAvisos(
    avisosIniciales: List<AvisoGeneralItem>? = null,
    avisosEntidad: List<AvisoGeneralEntidad> = emptyList(),
    gruposProfesor: List<String> = emptyList(),
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val azulClaro = Color(0xFFDCE6F1)

    val formatoFecha = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "MX"))
    }

    val listaBase: List<AvisoGeneralItem> = remember(avisosIniciales, avisosEntidad) {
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
                    id = "",
                    titulo = entidad.titulo.trim(),
                    descripcion = entidad.mensaje.trim().ifBlank { "Descripcion" },
                    fecha = metaExtra.trim()
                )
            }

            !avisosIniciales.isNullOrEmpty() -> avisosIniciales

            else -> listOf(
                AvisoGeneralItem(id = "aviso_prof_1", descripcion = "Descripcion")
            )
        }

        base.distinctBy { item: AvisoGeneralItem ->
            "${item.titulo.lowercase()}|${item.descripcion.lowercase()}|${item.fecha.lowercase()}"
        }
    }

    var filtroSeleccionado by remember { mutableStateOf("Todos") }


    val listaFiltrada = remember(listaBase, filtroSeleccionado) {
        if (filtroSeleccionado == "Todos") {
            listaBase
        } else {
            listaBase.filter { item ->
                val textoBuscable = "${item.titulo} ${item.descripcion} ${item.fecha}"
                textoBuscable.contains(filtroSeleccionado, ignoreCase = true) ||
                        textoBuscable.contains("Todos", ignoreCase = true) ||
                        textoBuscable.contains("General", ignoreCase = true)
            }
        }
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {

        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            itemsIndexed(
                items = listaFiltrada,
                key = { index: Int, aviso: AvisoGeneralItem ->
                    aviso.id.ifBlank {
                        "aviso_prof_${index}_${aviso.titulo.hashCode()}_${aviso.descripcion.hashCode()}"
                    }
                }
            ) { _: Int, aviso: AvisoGeneralItem ->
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