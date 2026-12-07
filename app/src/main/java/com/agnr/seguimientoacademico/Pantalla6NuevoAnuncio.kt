package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun Pantalla6NuevoAnuncio(
    autorPorDefecto: String = "",
    destinatariosPorDefecto: String = "Todos",
    onGuardarAnuncio: suspend (AvisoGeneralItem) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {},
    onRegistrarClick: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val scope = rememberCoroutineScope()

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var correlativo by remember { mutableIntStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        BarraSuperiorPantalla(
            tituloSeccion = "Perfil",
            esCuestionario = true,
            onAbrirMenu = onAbrirMenu,
            onRegresarConfirmado = onRegresar
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Nuevo anuncio",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        if (autorPorDefecto.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Autor: $autorPorDefecto",
                fontSize = 12.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        CampoEtiquetadoLocal(
            etiqueta = "Título del anuncio",
            valor = titulo,
            placeholderTexto = "Ej. Junta de inicio de ciclo"
        ) {
            titulo = it
            errorValidacion = null
        }

        CampoEtiquetadoLocal(
            etiqueta = "Descripción",
            valor = descripcion,
            placeholderTexto = "Escribe los detalles del anuncio..."
        ) {
            descripcion = it
            errorValidacion = null
        }

        if (errorValidacion != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorValidacion.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB91C1C),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            enabled = !guardando,
            onClick = {
                val tituloLimpio = titulo.trim()
                val descripcionLimpia = descripcion.trim()

                if (tituloLimpio.isEmpty() && descripcionLimpia.isEmpty()) {
                    errorValidacion = "Ingresa un título o una descripción para el anuncio."
                    return@Button
                }

                scope.launch {
                    guardando = true
                    try {
                        correlativo += 1
                        val nuevoAviso = AvisoGeneralItem(
                            id = "aviso_${System.currentTimeMillis()}_$correlativo",
                            titulo = tituloLimpio,
                            descripcion = descripcionLimpia.ifBlank { "Descripcion" },
                            fecha = destinatariosPorDefecto
                        )
                        onGuardarAnuncio(nuevoAviso)
                        titulo = ""
                        descripcion = ""
                        errorValidacion = null
                        onRegistrarClick()
                    } finally {
                        guardando = false
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = azulOscuro),
            modifier = Modifier
                .width(220.dp)
                .height(52.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else {
                Text(
                    text = "Registrar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}