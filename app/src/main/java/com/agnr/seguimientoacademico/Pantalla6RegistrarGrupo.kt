package com.agnr.seguimientoacademico

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

private fun normalizarNombreGrupo(valor: String): String =
    valor.removePrefix("Grupo ")
        .replace("°", "")
        .replace(" ", "")
        .trim()
        .uppercase()

@Composable
fun Pantalla6RegistrarGrupo(
    onGuardarGrupo: suspend (GrupoLocal) -> Unit = {},
    onAbrirMenu: () -> Unit = {},
    onRegresar: () -> Unit = {},
    onRegistrarClick: () -> Unit = {}
) {
    val fondo = Color(0xFFF5F8FB)
    val azulOscuro = Color(0xFF15395B)
    val scope = rememberCoroutineScope()

    var grupo by remember { mutableStateOf("") }
    val listaProfesores = remember { mutableStateListOf("") }
    var errorValidacion by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }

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
            text = "Registrar grupo",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = azulOscuro,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        CampoEtiquetadoLocal(
            etiqueta = "grupo (ej. 3A)",
            valor = grupo,
            placeholderTexto = "Ej. 3A"
        ) {
            grupo = it
            errorValidacion = null
        }

        listaProfesores.forEachIndexed { indice, valorProfesor ->
            val etiqueta = if (indice == 0) "Profesores" else "Profesores ${indice + 1}"
            CampoEtiquetadoLocal(
                etiqueta = etiqueta,
                valor = valorProfesor,
                placeholderTexto = "Nombre del profesor"
            ) { nuevoTexto ->
                listaProfesores[indice] = nuevoTexto
                errorValidacion = null
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            IconButton(
                onClick = { listaProfesores.add("") }
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = "Agregar campo de profesor",
                    tint = azulOscuro,
                    modifier = Modifier.size(36.dp)
                )
            }

            if (listaProfesores.size > 1) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { listaProfesores.removeAt(listaProfesores.lastIndex) }
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircleOutline,
                        contentDescription = "Quitar campo de profesor",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        if (errorValidacion != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorValidacion.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFB91C1C),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            enabled = !guardando,
            onClick = {
                val grupoLimpio = normalizarNombreGrupo(grupo)
                if (grupoLimpio.isEmpty()) {
                    errorValidacion = "Ingresa el nombre o clave del grupo (ej. 3A)."
                    return@Button
                }

                val profesLimpios = listaProfesores
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()

                scope.launch {
                    guardando = true
                    try {
                        onGuardarGrupo(
                            GrupoLocal(
                                grupo = grupoLimpio,
                                profesores = profesLimpios
                            )
                        )
                        grupo = ""
                        listaProfesores.clear()
                        listaProfesores.add("")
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