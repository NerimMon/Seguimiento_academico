package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agnr.seguimientoacademico.BarraSuperiorPantalla
import com.agnr.seguimientoacademico.GrupoLocal
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaProfesorRecadoGrupal(
    grupos: List<GrupoLocal>,
    onGuardarRecado: suspend (grupo: String, asunto: String, mensaje: String, fechaEnvio: Long) -> Boolean = { _, _, _, _ -> true },
    onAbrirMenu: () -> Unit,
    onRegresar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val opcionesGrupo = remember(grupos) {
        grupos.map { it.grupo }.filter { it.isNotBlank() }.ifEmpty { listOf("3A", "4B") }
    }

    var grupoSeleccionado by remember(opcionesGrupo) { mutableStateOf(opcionesGrupo.first()) }
    var menuExpandido by remember { mutableStateOf(false) }
    var asunto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var guardando by remember { mutableStateOf(false) }
    var estadoTexto by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            BarraSuperiorPantalla(
                tituloSeccion = "Recado grupal",
                esCuestionario = true,
                onAbrirMenu = onAbrirMenu,
                onRegresarConfirmado = onRegresar
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = menuExpandido,
                onExpandedChange = { menuExpandido = !menuExpandido }
            ) {
                OutlinedTextField(
                    value = grupoSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Grupo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpandido) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    opcionesGrupo.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                grupoSeleccionado = opcion
                                menuExpandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = asunto,
                onValueChange = {
                    asunto = it
                    estadoTexto = null
                },
                label = { Text("Asunto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = mensaje,
                onValueChange = {
                    mensaje = it
                    estadoTexto = null
                },
                label = { Text("Mensaje para tutores del grupo") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (estadoTexto != null) {
                Text(
                    text = estadoTexto!!,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val asuntoLimpio = asunto.trim()
                    val mensajeLimpio = mensaje.trim()
                    if (asuntoLimpio.isEmpty() || mensajeLimpio.isEmpty()) {
                        estadoTexto = "Escribe asunto y mensaje antes de enviar."
                        return@Button
                    }

                    guardando = true
                    scope.launch {
                        try {
                            val ahora = System.currentTimeMillis()
                            val sincronizado = onGuardarRecado(
                                grupoSeleccionado,
                                asuntoLimpio,
                                mensajeLimpio,
                                ahora
                            )
                            val fechaLegible = SimpleDateFormat("dd/MM HH:mm", Locale("es", "MX"))
                                .format(Date(ahora))
                            estadoTexto = if (sincronizado) {
                                "Recado enviado y sincronizado ($fechaLegible)."
                            } else {
                                "Recado guardado localmente pendiente de sincronización ($fechaLegible)."
                            }
                            asunto = ""
                            mensaje = ""
                        } finally {
                            guardando = false
                        }
                    }
                }
            ) {
                Text(if (guardando) "Enviando..." else "Enviar recado")
            }
        }
    }
}