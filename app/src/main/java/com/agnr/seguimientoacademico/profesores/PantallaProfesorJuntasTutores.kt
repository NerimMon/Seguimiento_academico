package com.agnr.seguimientoacademico.profesores

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agnr.seguimientoacademico.BarraSuperiorPantalla
import com.agnr.seguimientoacademico.data.local.CitaTutorEntidad
import kotlinx.coroutines.launch

@Composable
fun PantallaProfesorCitasPendientes(
    citas: List<CitaTutorEntidad> = emptyList(),
    onActualizarEstadoCita: suspend (cita: CitaTutorEntidad, nuevoEstado: String) -> Boolean = { _, _ -> true },
    onAbrirMenu: () -> Unit,
    onRegresar: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            BarraSuperiorPantalla(
                tituloSeccion = "Citas con tutores",
                esCuestionario = false,
                onAbrirMenu = onAbrirMenu,
                onRegresarConfirmado = onRegresar
            )
        }
    ) { paddingValues ->
        if (citas.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No hay citas registradas por el momento.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = citas,
                    key = { "${it.alumno}_${it.horarioSolicitado}_${it.id}" }
                ) { cita ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = cita.alumno,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tutor: ${cita.tutor}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Motivo: ${cita.motivo}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Horario: ${cita.horarioSolicitado} · Estado: ${cita.estado}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        scope.launch {
                                            onActualizarEstadoCita(cita, "Confirmada")
                                        }
                                    }
                                ) {
                                    Text("Confirmar")
                                }
                                OutlinedButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        scope.launch {
                                            onActualizarEstadoCita(cita, "Reprogramada")
                                        }
                                    }
                                ) {
                                    Text("Reprogramar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}