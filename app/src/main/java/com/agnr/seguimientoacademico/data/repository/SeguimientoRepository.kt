package com.agnr.seguimientoacademico.data.repository

import android.util.Log
import com.agnr.seguimientoacademico.RolUsuario
import com.agnr.seguimientoacademico.data.local.AlumnoEntidad
import com.agnr.seguimientoacademico.data.local.AsistenciaEntidad
import com.agnr.seguimientoacademico.data.local.AvisoGeneralEntidad
import com.agnr.seguimientoacademico.data.local.CalificacionEntidad
import com.agnr.seguimientoacademico.data.local.CitaTutorEntidad
import com.agnr.seguimientoacademico.data.local.GrupoEntidad
import com.agnr.seguimientoacademico.data.local.JuntaTutorEntidad
import com.agnr.seguimientoacademico.data.local.ProfesorEntidad
import com.agnr.seguimientoacademico.data.local.RecadoGrupalEntidad
import com.agnr.seguimientoacademico.data.local.ReporteActividadEntidad
import com.agnr.seguimientoacademico.data.local.SeguimientoDatabase
import com.agnr.seguimientoacademico.data.local.TutorEntidad
import com.agnr.seguimientoacademico.data.local.UsuarioEntidad
import com.agnr.seguimientoacademico.data.remote.FirestoreDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SeguimientoRepository(
    private val db: SeguimientoDatabase,
    private val remote: FirestoreDataSource = FirestoreDataSource()
) {
    companion object {
        private const val TAG = "SeguimientoRepo"
    }

    private val usuarioDao = db.usuarioDao()
    private val alumnoDao = db.alumnoDao()
    private val profesorDao = db.profesorDao()
    private val tutorDao = db.tutorDao()
    private val grupoDao = db.grupoDao()
    private val operacionDao = db.operacionProfesorDao()
    private val avisoDao = db.avisoGeneralDao()

    // --- SINCRONIZACIÓN GENERAL ---
    suspend fun sincronizarTodo(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                sincronizarUsuarios().getOrThrow()
                sincronizarProfesores().getOrThrow()
                sincronizarAlumnos().getOrThrow()
                sincronizarTutores().getOrThrow()
                sincronizarGrupos().getOrThrow()
                sincronizarAvisos().getOrThrow()
                sincronizarRecados().getOrThrow()
                sincronizarReportes().getOrThrow()
                sincronizarJuntas().getOrThrow()
                sincronizarCitas().getOrThrow()
                sincronizarAsistencias().getOrThrow()
                sincronizarCalificaciones().getOrThrow()
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarTodo()", error)
            }
        }

    // --- USUARIOS ---
    fun observarUsuarios(): Flow<List<UsuarioEntidad>> = usuarioDao.observarUsuarios()

    suspend fun autenticarUsuario(usuario: String, contrasena: String): UsuarioEntidad? =
        withContext(Dispatchers.IO) {
            usuarioDao.autenticar(usuario.trim(), contrasena)
        }

    suspend fun guardarUsuario(usuario: UsuarioEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val idUsuario = usuario.usuario.trim()
            if (idUsuario.isEmpty()) return@withContext false

            val local = usuario.copy(
                usuario = idUsuario,
                ultimaActualizacion = System.currentTimeMillis(),
                pendienteSync = true
            )
            usuarioDao.insertar(local)

            return@withContext try {
                remote.upsertDocumento("usuarios", local.usuario, local.aMapa())
                usuarioDao.insertar(local.copy(pendienteSync = false))
                true
            } catch (e: Exception) {
                Log.w(TAG, "Usuario ${local.usuario} guardado localmente pendiente de sync", e)
                false
            }
        }

    suspend fun sincronizarUsuarios(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val actuales = usuarioDao.observarUsuarios().first()
                val porId = actuales.associateBy { it.usuario }
                val pendientes = actuales.filter { it.pendienteSync }
                val idsPendientes = pendientes.map { it.usuario }.toSet()

                for (pendiente in pendientes) {
                    remote.upsertDocumento("usuarios", pendiente.usuario, pendiente.aMapa())
                    usuarioDao.insertar(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("usuarios")
                    .mapNotNull { (id, data) -> data.aUsuarioEntidad(id) }
                    .filterNot { it.usuario in idsPendientes }
                    .filter { remoto ->
                        val localExistente = porId[remoto.usuario]
                        localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                    }

                if (remotos.isNotEmpty()) {
                    usuarioDao.insertarTodos(remotos)
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarUsuarios()", error)
            }
        }

    // --- SUBIDA DE PENDIENTES / DATOS LOCALES A FIRESTORE ---
    suspend fun subirDatosActualesAFirestore(): Result<Unit> =
        withContext(Dispatchers.IO) {
            Log.d(TAG, "Iniciando subirDatosActualesAFirestore()")
            runCatching {
                val alumnosPendientes = alumnoDao.observarAlumnos().first().filter { it.pendienteSync }
                Log.d(TAG, "Alumnos pendientes encontrados: ${alumnosPendientes.size}")
                for (alumno in alumnosPendientes) {
                    if (alumno.matricula.isBlank()) continue
                    remote.upsertDocumento("alumnos", alumno.matricula, alumno.aMapa())
                    alumnoDao.insertar(alumno.copy(pendienteSync = false))
                    Log.d(TAG, "Subido alumno ${alumno.matricula}")
                }

                val profesoresPendientes = profesorDao.obtenerPendientes()
                Log.d(TAG, "Profesores pendientes encontrados: ${profesoresPendientes.size}")
                for (profesor in profesoresPendientes) {
                    if (profesor.numeroEmpleado.isBlank()) continue
                    remote.upsertDocumento("profesores", profesor.numeroEmpleado, profesor.aMapa())
                    profesorDao.marcarSincronizado(profesor.numeroEmpleado)
                    Log.d(TAG, "Subido profesor ${profesor.numeroEmpleado}")
                }

                val tutoresPendientes = tutorDao.obtenerPendientes()
                Log.d(TAG, "Tutores pendientes encontrados: ${tutoresPendientes.size}")
                for (tutor in tutoresPendientes) {
                    if (tutor.correo.isBlank()) continue
                    remote.upsertDocumento("tutores", tutor.correo, tutor.aMapa())
                    tutorDao.marcarSincronizado(tutor.correo)
                    Log.d(TAG, "Subido tutor ${tutor.correo}")
                }

                val gruposPendientes = grupoDao.observarGrupos().first().filter { it.pendienteSync }
                Log.d(TAG, "Grupos pendientes encontrados: ${gruposPendientes.size}")
                for (grupo in gruposPendientes) {
                    if (grupo.grupo.isBlank()) continue
                    remote.upsertDocumento("grupos", grupo.grupo, grupo.aMapa())
                    grupoDao.insertar(grupo.copy(pendienteSync = false))
                    Log.d(TAG, "Subido grupo ${grupo.grupo}")
                }

                val usuariosPendientes = usuarioDao.observarUsuarios().first().filter { it.pendienteSync }
                Log.d(TAG, "Usuarios pendientes encontrados: ${usuariosPendientes.size}")
                for (usuario in usuariosPendientes) {
                    if (usuario.usuario.isBlank()) continue
                    remote.upsertDocumento("usuarios", usuario.usuario, usuario.aMapa())
                    usuarioDao.insertar(usuario.copy(pendienteSync = false))
                    Log.d(TAG, "Subido usuario ${usuario.usuario}")
                }

                val avisosPendientes = avisoDao.obtenerPendientes()
                Log.d(TAG, "Avisos pendientes encontrados: ${avisosPendientes.size}")
                for (aviso in avisosPendientes) {
                    val docId = aviso.docIdFirestore()
                    remote.upsertDocumento("avisos", docId, aviso.aMapa())
                    avisoDao.insertar(aviso.copy(pendienteSync = false))
                    Log.d(TAG, "Subido aviso $docId")
                }

                val reportesPendientes = operacionDao.observarReportes().first().filter { it.pendienteSync }
                for (reporte in reportesPendientes) {
                    val docId = "${reporte.fechaRegistro}_${reporte.matriculaSafeId()}"
                    remote.upsertDocumento("reportes_actividad", docId, reporte.aMapa())
                    operacionDao.insertarReporte(reporte.copy(pendienteSync = false))
                }

                val recadosPendientes = operacionDao.observarRecados().first().filter { it.pendienteSync }
                for (recado in recadosPendientes) {
                    val docId = "${recado.grupo.claveSegura()}_${recado.fechaEnvio}"
                    remote.upsertDocumento("recados_grupales", docId, recado.aMapa())
                    operacionDao.insertarRecado(recado.copy(pendienteSync = false))
                }

                val juntasPendientes = operacionDao.observarJuntas().first().filter { it.pendienteSync }
                for (junta in juntasPendientes) {
                    val docId = "${junta.grupo.claveSegura()}_${junta.fechaHora.claveSegura()}"
                    remote.upsertDocumento("juntas_tutores", docId, junta.aMapa())
                    operacionDao.insertarJunta(junta.copy(pendienteSync = false))
                }

                val citasPendientes = operacionDao.observarCitas().first().filter { it.pendienteSync }
                for (cita in citasPendientes) {
                    val docId = "${cita.alumno.claveSegura()}_${cita.horarioSolicitado.claveSegura()}"
                    remote.upsertDocumento("citas_tutores", docId, cita.aMapa())
                    operacionDao.upsertCita(cita.copy(pendienteSync = false))
                }

                Log.d(TAG, "Finalizó subirDatosActualesAFirestore() correctamente")
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en subirDatosActualesAFirestore()", error)
            }
        }

    // --- AVISOS GENERALES ---
    fun observarAvisos(): Flow<List<AvisoGeneralEntidad>> = avisoDao.observarAvisos()

    suspend fun guardarAviso(aviso: AvisoGeneralEntidad): Boolean = withContext(Dispatchers.IO) {
        val tituloLimpio = aviso.titulo.trim()
        val mensajeLimpio = aviso.mensaje.trim()
        if (tituloLimpio.isEmpty() && mensajeLimpio.isEmpty()) return@withContext false

        val ahora = System.currentTimeMillis()
        val local = aviso.copy(
            titulo = tituloLimpio,
            mensaje = mensajeLimpio,
            destinatarios = aviso.destinatarios.trim().ifBlank { "Todos" },
            autor = aviso.autor.trim(),
            fechaPublicacion = if (aviso.fechaPublicacion > 0L) aviso.fechaPublicacion else ahora,
            ultimaActualizacion = ahora,
            pendienteSync = true
        )
        val idInsertado = avisoDao.insertar(local)
        val entidadConId = local.copy(id = idInsertado)

        return@withContext try {
            remote.upsertDocumento("avisos", entidadConId.docIdFirestore(), entidadConId.aMapa())
            avisoDao.insertar(entidadConId.copy(pendienteSync = false))
            true
        } catch (e: Exception) {
            Log.w(TAG, "Aviso '${entidadConId.titulo}' guardado localmente pendiente de sync", e)
            false
        }
    }

    suspend fun eliminarAviso(aviso: AvisoGeneralEntidad): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val docId = aviso.docIdFirestore()
            avisoDao.eliminarPorId(aviso.id)
            remote.eliminarDocumento("avisos", docId)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error al eliminar aviso '${aviso.titulo}'", e)
            false
        }
    }

    suspend fun sincronizarAvisos(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pendientes = avisoDao.obtenerPendientes()
            val idsPendientes = pendientes.map { it.docIdFirestore() }.toSet()

            for (pendiente in pendientes) {
                val docId = pendiente.docIdFirestore()
                remote.upsertDocumento("avisos", docId, pendiente.aMapa())
                avisoDao.insertar(pendiente.copy(pendienteSync = false))
            }

            val documentosRemotos = remote.obtenerDocumentos("avisos")
            val idsRemotos = documentosRemotos.map { it.first }.toSet()

            val actuales = avisoDao.observarAvisos().first()
            val porDocId = actuales.associateBy { it.docIdFirestore() }

            // Eliminar en Room los avisos sincronizados que ya fueron borrados en Firestore
            actuales
                .filter { local -> !local.pendienteSync && local.docIdFirestore() !in idsRemotos }
                .forEach { obsoleto ->
                    avisoDao.eliminarPorId(obsoleto.id)
                }

            val remotos = documentosRemotos
                .mapNotNull { (id, data) -> data.aAvisoGeneralEntidad(id) }
                .filterNot { it.docIdFirestore() in idsPendientes }
                .filter { remoto ->
                    val localExistente = porDocId[remoto.docIdFirestore()]
                    localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                }

            if (remotos.isNotEmpty()) {
                avisoDao.insertarTodos(remotos)
            }
            Unit
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarAvisos()", error)
        }
    }

    // --- ALUMNOS ---
    fun observarAlumnos(): Flow<List<AlumnoEntidad>> = alumnoDao.observarAlumnos()

    fun observarAlumnosPorGrado(grado: String): Flow<List<AlumnoEntidad>> =
        alumnoDao.observarAlumnosPorGrado(grado)

    suspend fun guardarAlumno(alumno: AlumnoEntidad): Boolean = withContext(Dispatchers.IO) {
        val idMatricula = alumno.matricula.trim()
        if (idMatricula.isEmpty()) return@withContext false

        val local = alumno.copy(
            matricula = idMatricula,
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        alumnoDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("alumnos", local.matricula, local.aMapa())
            alumnoDao.insertar(local.copy(pendienteSync = false))
            true
        } catch (e: Exception) {
            Log.w(TAG, "Alumno ${local.matricula} guardado localmente pendiente de sync", e)
            false
        }
    }

    suspend fun sincronizarAlumnos(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val actuales = alumnoDao.observarAlumnos().first()
            val porId = actuales.associateBy { it.matricula }
            val pendientes = actuales.filter { it.pendienteSync }
            val idsPendientes = pendientes.map { it.matricula }.toSet()

            for (pendiente in pendientes) {
                if (pendiente.matricula.isBlank()) continue
                remote.upsertDocumento("alumnos", pendiente.matricula, pendiente.aMapa())
                alumnoDao.insertar(pendiente.copy(pendienteSync = false))
            }

            val remotos = remote.obtenerDocumentos("alumnos")
                .mapNotNull { (id, data) -> data.aAlumnoEntidad(id) }
                .filterNot { it.matricula in idsPendientes }
                .filter { remoto ->
                    val localExistente = porId[remoto.matricula]
                    localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                }

            if (remotos.isNotEmpty()) {
                alumnoDao.insertarTodos(remotos)
            }
            Unit
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarAlumnos()", error)
        }
    }

    // --- PROFESORES ---
    fun observarProfesores(): Flow<List<ProfesorEntidad>> = profesorDao.observarProfesores()

    suspend fun guardarProfesor(profesor: ProfesorEntidad): Boolean = withContext(Dispatchers.IO) {
        val idEmpleado = profesor.numeroEmpleado.trim()
        if (idEmpleado.isEmpty()) return@withContext false

        val local = profesor.copy(
            numeroEmpleado = idEmpleado,
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        profesorDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("profesores", local.numeroEmpleado, local.aMapa())
            profesorDao.marcarSincronizado(local.numeroEmpleado)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Profesor ${local.numeroEmpleado} guardado localmente pendiente de sync", e)
            false
        }
    }

    suspend fun sincronizarProfesores(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val actuales = profesorDao.observarProfesores().first()
            val porId = actuales.associateBy { it.numeroEmpleado }
            val pendientes = profesorDao.obtenerPendientes()
            val idsPendientes = pendientes.map { it.numeroEmpleado }.toSet()

            for (pendiente in pendientes) {
                if (pendiente.numeroEmpleado.isBlank()) continue
                remote.upsertDocumento("profesores", pendiente.numeroEmpleado, pendiente.aMapa())
                profesorDao.marcarSincronizado(pendiente.numeroEmpleado)
            }

            val remotos = remote.obtenerDocumentos("profesores")
                .mapNotNull { (id, data) -> data.aProfesorEntidad(id) }
                .filterNot { it.numeroEmpleado in idsPendientes }
                .filter { remoto ->
                    val localExistente = porId[remoto.numeroEmpleado]
                    localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                }

            if (remotos.isNotEmpty()) {
                profesorDao.insertarTodos(remotos)
            }
            Unit
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarProfesores()", error)
        }
    }

    // --- TUTORES ---
    fun observarTutores(): Flow<List<TutorEntidad>> = tutorDao.observarTutores()

    suspend fun guardarTutor(tutor: TutorEntidad): Boolean = withContext(Dispatchers.IO) {
        val idDoc = tutor.correo.trim().lowercase().ifBlank { tutor.usuario.trim() }
        if (idDoc.isBlank()) return@withContext false

        val local = tutor.copy(
            correo = idDoc,
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        tutorDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("tutores", local.correo, local.aMapa())
            tutorDao.marcarSincronizado(local.correo)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Tutor ${local.correo} guardado localmente pendiente de sync", e)
            false
        }
    }

    suspend fun sincronizarTutores(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val actuales = tutorDao.observarTutores().first()
            val porId = actuales.associateBy { it.correo }
            val pendientes = tutorDao.obtenerPendientes()
            val idsPendientes = pendientes.map { it.correo }.toSet()

            for (pendiente in pendientes) {
                if (pendiente.correo.isBlank()) continue
                remote.upsertDocumento("tutores", pendiente.correo, pendiente.aMapa())
                tutorDao.marcarSincronizado(pendiente.correo)
            }

            val remotos = remote.obtenerDocumentos("tutores")
                .mapNotNull { (id, data) -> data.aTutorEntidad(id) }
                .filterNot { it.correo in idsPendientes }
                .filter { remoto ->
                    val localExistente = porId[remoto.correo]
                    localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                }

            if (remotos.isNotEmpty()) {
                tutorDao.insertarTodos(remotos)
            }
            Unit
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarTutores()", error)
        }
    }

    // --- GRUPOS ---
    fun observarGrupos(): Flow<List<GrupoEntidad>> = grupoDao.observarGrupos()

    suspend fun guardarGrupo(grupo: GrupoEntidad): Boolean = withContext(Dispatchers.IO) {
        val idGrupo = grupo.grupo.trim()
        if (idGrupo.isEmpty()) return@withContext false

        val local = grupo.copy(
            grupo = idGrupo,
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        grupoDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("grupos", local.grupo, local.aMapa())
            grupoDao.insertar(local.copy(pendienteSync = false))
            true
        } catch (e: Exception) {
            Log.w(TAG, "Grupo ${local.grupo} guardado localmente pendiente de sync", e)
            false
        }
    }

    suspend fun sincronizarGrupos(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val actuales = grupoDao.observarGrupos().first()
            val porId = actuales.associateBy { it.grupo }
            val pendientes = actuales.filter { it.pendienteSync }
            val idsPendientes = pendientes.map { it.grupo }.toSet()

            for (pendiente in pendientes) {
                if (pendiente.grupo.isBlank()) continue
                remote.upsertDocumento("grupos", pendiente.grupo, pendiente.aMapa())
                grupoDao.insertar(pendiente.copy(pendienteSync = false))
            }

            val remotos = remote.obtenerDocumentos("grupos")
                .mapNotNull { (id, data) -> data.aGrupoEntidad(id) }
                .filterNot { it.grupo in idsPendientes }
                .filter { remoto ->
                    val localExistente = porId[remoto.grupo]
                    localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                }

            if (remotos.isNotEmpty()) {
                grupoDao.insertarTodos(remotos)
            }
            Unit
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarGrupos()", error)
        }
    }

    // --- OPERACIONES DE PROFESOR ---
    suspend fun obtenerAsistencias(grupo: String, fecha: String): List<AsistenciaEntidad> =
        withContext(Dispatchers.IO) {
            operacionDao.obtenerAsistencias(grupo, fecha)
        }

    suspend fun obtenerAsistenciasPorGrupo(grupo: String): List<AsistenciaEntidad> =
        withContext(Dispatchers.IO) {
            operacionDao.obtenerAsistenciasPorGrupo(grupo)
        }

    suspend fun guardarAsistencias(registros: List<AsistenciaEntidad>): Boolean =
        withContext(Dispatchers.IO) {
            if (registros.isEmpty()) return@withContext true
            val ahora = System.currentTimeMillis()
            val locales = registros.map {
                it.copy(ultimaActualizacion = ahora, pendienteSync = true)
            }
            operacionDao.insertarAsistencias(locales)

            return@withContext try {
                for (item in locales) {
                    val docId = "${item.grupo.claveSegura()}_${item.fecha.claveSegura()}_${item.matriculaAlumno.claveSegura()}"
                    remote.upsertDocumento("asistencias", docId, item.aMapa())
                }
                operacionDao.insertarAsistencias(locales.map { it.copy(pendienteSync = false) })
                true
            } catch (e: Exception) {
                Log.w(TAG, "Asistencias guardadas localmente pendientes de sync", e)
                false
            }
        }

    suspend fun sincronizarAsistencias(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val remotos = remote.obtenerDocumentos("asistencias")
                    .mapNotNull { (id, data) -> data.aAsistenciaEntidad(id) }
                if (remotos.isNotEmpty()) {
                    operacionDao.insertarAsistencias(remotos.map { it.copy(pendienteSync = false) })
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarAsistencias()", error)
            }
        }

    suspend fun obtenerCalificaciones(grupo: String, parcial: String): List<CalificacionEntidad> =
        withContext(Dispatchers.IO) {
            operacionDao.obtenerCalificaciones(grupo, parcial)
        }

    suspend fun obtenerCalificacionesPorGrupo(grupo: String): List<CalificacionEntidad> =
        withContext(Dispatchers.IO) {
            operacionDao.obtenerCalificacionesPorGrupo(grupo)
        }

    suspend fun guardarCalificaciones(registros: List<CalificacionEntidad>): Boolean =
        withContext(Dispatchers.IO) {
            if (registros.isEmpty()) return@withContext true
            val ahora = System.currentTimeMillis()
            val locales = registros.map {
                it.copy(ultimaActualizacion = ahora, pendienteSync = true)
            }
            operacionDao.insertarCalificaciones(locales)

            return@withContext try {
                for (item in locales) {
                    val docId = "${item.grupo.claveSegura()}_${item.parcial.claveSegura()}_${item.matriculaAlumno.claveSegura()}"
                    remote.upsertDocumento("calificaciones", docId, item.aMapa())
                }
                operacionDao.insertarCalificaciones(locales.map { it.copy(pendienteSync = false) })
                true
            } catch (e: Exception) {
                Log.w(TAG, "Calificaciones guardadas localmente pendientes de sync", e)
                false
            }
        }

    suspend fun sincronizarCalificaciones(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val remotos = remote.obtenerDocumentos("calificaciones")
                    .mapNotNull { (id, data) -> data.aCalificacionEntidad(id) }
                if (remotos.isNotEmpty()) {
                    operacionDao.insertarCalificaciones(remotos.map { it.copy(pendienteSync = false) })
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarCalificaciones()", error)
            }
        }

    fun observarReportes(): Flow<List<ReporteActividadEntidad>> = operacionDao.observarReportes()

    suspend fun guardarReporte(reporte: ReporteActividadEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = reporte.copy(
                ultimaActualizacion = System.currentTimeMillis(),
                pendienteSync = true
            )
            operacionDao.insertarReporte(local)

            return@withContext try {
                val docId = "${local.fechaRegistro}_${local.matriculaSafeId()}"
                remote.upsertDocumento("reportes_actividad", docId, local.aMapa())
                operacionDao.insertarReporte(local.copy(pendienteSync = false))
                true
            } catch (e: Exception) {
                Log.w(TAG, "Reporte guardado localmente pendiente de sync", e)
                false
            }
        }

    suspend fun sincronizarReportes(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val actuales = operacionDao.observarReportes().first()
                val porClave = actuales.associateBy { "${it.fechaRegistro}_${it.matriculaSafeId()}" }
                val pendientes = actuales.filter { it.pendienteSync }
                val clavesPendientes = pendientes.map { "${it.fechaRegistro}_${it.matriculaSafeId()}" }.toSet()

                for (pendiente in pendientes) {
                    val docId = "${pendiente.fechaRegistro}_${pendiente.matriculaSafeId()}"
                    remote.upsertDocumento("reportes_actividad", docId, pendiente.aMapa())
                    operacionDao.insertarReporte(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("reportes_actividad")
                    .mapNotNull { (id, data) -> data.aReporteActividadEntidad(id) }
                    .filterNot { "${it.fechaRegistro}_${it.matriculaSafeId()}" in clavesPendientes }
                    .filter { remoto ->
                        val localExistente = porClave["${remoto.fechaRegistro}_${remoto.matriculaSafeId()}"]
                        localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                    }

                for (remoto in remotos) {
                    operacionDao.insertarReporte(remoto.copy(pendienteSync = false))
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarReportes()", error)
            }
        }

    fun observarRecados(): Flow<List<RecadoGrupalEntidad>> = operacionDao.observarRecados()

    suspend fun guardarRecado(recado: RecadoGrupalEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = recado.copy(
                ultimaActualizacion = System.currentTimeMillis(),
                pendienteSync = true
            )
            operacionDao.insertarRecado(local)

            return@withContext try {
                val docId = "${local.grupo.claveSegura()}_${local.fechaEnvio}"
                remote.upsertDocumento("recados_grupales", docId, local.aMapa())
                operacionDao.insertarRecado(local.copy(pendienteSync = false))
                true
            } catch (e: Exception) {
                Log.w(TAG, "Recado guardado localmente pendiente de sync", e)
                false
            }
        }

    suspend fun sincronizarRecados(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val actuales = operacionDao.observarRecados().first()
                val porClave = actuales.associateBy { "${it.grupo.claveSegura()}_${it.fechaEnvio}" }
                val pendientes = actuales.filter { it.pendienteSync }
                val clavesPendientes = pendientes.map { "${it.grupo.claveSegura()}_${it.fechaEnvio}" }.toSet()

                for (pendiente in pendientes) {
                    val docId = "${pendiente.grupo.claveSegura()}_${pendiente.fechaEnvio}"
                    remote.upsertDocumento("recados_grupales", docId, pendiente.aMapa())
                    operacionDao.insertarRecado(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("recados_grupales")
                    .mapNotNull { (id, data) -> data.aRecadoGrupalEntidad(id) }
                    .filterNot { "${it.grupo.claveSegura()}_${it.fechaEnvio}" in clavesPendientes }
                    .filter { remoto ->
                        val localExistente = porClave["${remoto.grupo.claveSegura()}_${remoto.fechaEnvio}"]
                        localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                    }

                for (remoto in remotos) {
                    operacionDao.insertarRecado(remoto.copy(pendienteSync = false))
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarRecados()", error)
            }
        }

    fun observarJuntas(): Flow<List<JuntaTutorEntidad>> = operacionDao.observarJuntas()

    suspend fun guardarJunta(junta: JuntaTutorEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = junta.copy(
                ultimaActualizacion = System.currentTimeMillis(),
                pendienteSync = true
            )
            operacionDao.insertarJunta(local)

            return@withContext try {
                val docId = "${local.grupo.claveSegura()}_${local.fechaHora.claveSegura()}"
                remote.upsertDocumento("juntas_tutores", docId, local.aMapa())
                operacionDao.insertarJunta(local.copy(pendienteSync = false))
                true
            } catch (e: Exception) {
                Log.w(TAG, "Junta guardada localmente pendiente de sync", e)
                false
            }
        }

    suspend fun sincronizarJuntas(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val actuales = operacionDao.observarJuntas().first()
                val porClave = actuales.associateBy { "${it.grupo.claveSegura()}_${it.fechaHora.claveSegura()}" }
                val pendientes = actuales.filter { it.pendienteSync }
                val clavesPendientes = pendientes.map { "${it.grupo.claveSegura()}_${it.fechaHora.claveSegura()}" }.toSet()

                for (pendiente in pendientes) {
                    val docId = "${pendiente.grupo.claveSegura()}_${pendiente.fechaHora.claveSegura()}"
                    remote.upsertDocumento("juntas_tutores", docId, pendiente.aMapa())
                    operacionDao.insertarJunta(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("juntas_tutores")
                    .mapNotNull { (id, data) -> data.aJuntaTutorEntidad(id) }
                    .filterNot { "${it.grupo.claveSegura()}_${it.fechaHora.claveSegura()}" in clavesPendientes }
                    .filter { remoto ->
                        val localExistente = porClave["${remoto.grupo.claveSegura()}_${remoto.fechaHora.claveSegura()}"]
                        localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                    }

                for (remoto in remotos) {
                    operacionDao.insertarJunta(remoto.copy(pendienteSync = false))
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarJuntas()", error)
            }
        }

    fun observarCitas(): Flow<List<CitaTutorEntidad>> = operacionDao.observarCitas()

    suspend fun guardarCita(cita: CitaTutorEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = cita.copy(
                ultimaActualizacion = System.currentTimeMillis(),
                pendienteSync = true
            )
            operacionDao.upsertCita(local)

            return@withContext try {
                val docId = "${local.alumno.claveSegura()}_${local.horarioSolicitado.claveSegura()}"
                remote.upsertDocumento("citas_tutores", docId, local.aMapa())
                operacionDao.upsertCita(local.copy(pendienteSync = false))
                true
            } catch (e: Exception) {
                Log.w(TAG, "Cita guardada localmente pendiente de sync", e)
                false
            }
        }

    suspend fun sincronizarCitas(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val actuales = operacionDao.observarCitas().first()
                val porClave = actuales.associateBy { "${it.alumno.claveSegura()}_${it.horarioSolicitado.claveSegura()}" }
                val pendientes = actuales.filter { it.pendienteSync }
                val clavesPendientes = pendientes.map { "${it.alumno.claveSegura()}_${it.horarioSolicitado.claveSegura()}" }.toSet()

                for (pendiente in pendientes) {
                    val docId = "${pendiente.alumno.claveSegura()}_${pendiente.horarioSolicitado.claveSegura()}"
                    remote.upsertDocumento("citas_tutores", docId, pendiente.aMapa())
                    operacionDao.upsertCita(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("citas_tutores")
                    .mapNotNull { (id, data) -> data.aCitaTutorEntidad(id) }
                    .filterNot { "${it.alumno.claveSegura()}_${it.horarioSolicitado.claveSegura()}" in clavesPendientes }
                    .filter { remoto ->
                        val localExistente = porClave["${remoto.alumno.claveSegura()}_${remoto.horarioSolicitado.claveSegura()}"]
                        localExistente == null || remoto.ultimaActualizacion >= localExistente.ultimaActualizacion
                    }

                for (remoto in remotos) {
                    operacionDao.upsertCita(remoto.copy(pendienteSync = false))
                }
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en sincronizarCitas()", error)
            }
        }

    // --- MAPPERS ---
    private fun String.claveSegura(): String =
        trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)

    private fun ReporteActividadEntidad.matriculaSafeId(): String =
        alumnoNombre.claveSegura().ifBlank { "general" }

    private fun AvisoGeneralEntidad.docIdFirestore(): String =
        "${fechaPublicacion}_${titulo.claveSegura().ifBlank { "aviso" }}"

    private fun AvisoGeneralEntidad.aMapa(): Map<String, Any> = mapOf(
        "titulo" to titulo,
        "mensaje" to mensaje,
        "destinatarios" to destinatarios,
        "autor" to autor,
        "fechaPublicacion" to fechaPublicacion,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aAvisoGeneralEntidad(docId: String): AvisoGeneralEntidad? {
        val tituloDoc = (this["titulo"] as? String).orEmpty().trim()
        val mensajeDoc = (this["mensaje"] as? String).orEmpty().trim()
        if (tituloDoc.isEmpty() && mensajeDoc.isEmpty()) return null

        val fechaDoc = (this["fechaPublicacion"] as? Number)?.toLong()
            ?: docId.substringBefore("_").toLongOrNull()
            ?: System.currentTimeMillis()

        return AvisoGeneralEntidad(
            titulo = tituloDoc,
            mensaje = mensajeDoc,
            destinatarios = (this["destinatarios"] as? String)?.ifBlank { "Todos" } ?: "Todos",
            autor = this["autor"] as? String ?: "",
            fechaPublicacion = fechaDoc,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong() ?: fechaDoc,
            pendienteSync = false
        )
    }

    private fun UsuarioEntidad.aMapa(): Map<String, Any> = mapOf(
        "usuario" to usuario,
        "contrasena" to contrasena,
        "rol" to rol.name,
        "nombre" to nombre,
        "puesto" to puesto,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aUsuarioEntidad(docId: String): UsuarioEntidad? {
        val nombreUsuario = (this["usuario"] as? String)?.ifBlank { null } ?: docId
        if (nombreUsuario.isBlank()) return null
        val rol = parseRol(this["rol"])
        return UsuarioEntidad(
            usuario = nombreUsuario,
            contrasena = this["contrasena"] as? String ?: "",
            rol = rol,
            nombre = this["nombre"] as? String ?: "",
            puesto = this["puesto"] as? String ?: "",
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun AlumnoEntidad.aMapa(): Map<String, Any> = mapOf(
        "matricula" to matricula,
        "nombres" to nombres,
        "apellidoMaterno" to apellidoMaterno,
        "apellidoPaterno" to apellidoPaterno,
        "fechaNacimiento" to fechaNacimiento,
        "correoTutor" to correoTutor,
        "grado" to grado,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aAlumnoEntidad(docId: String): AlumnoEntidad? {
        val matricula = (this["matricula"] as? String)?.ifBlank { null } ?: docId
        val nombres = this["nombres"] as? String ?: return null
        return AlumnoEntidad(
            matricula = matricula,
            nombres = nombres,
            apellidoMaterno = this["apellidoMaterno"] as? String ?: "",
            apellidoPaterno = this["apellidoPaterno"] as? String ?: "",
            fechaNacimiento = this["fechaNacimiento"] as? String ?: "",
            correoTutor = this["correoTutor"] as? String ?: "",
            grado = this["grado"] as? String ?: "",
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun ProfesorEntidad.aMapa(): Map<String, Any> = mapOf(
        "numeroEmpleado" to numeroEmpleado,
        "nombres" to nombres,
        "apellidoMaterno" to apellidoMaterno,
        "apellidoPaterno" to apellidoPaterno,
        "correo" to correo,
        "telefono" to telefono,
        "materias" to materias,
        "activo" to activo,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aProfesorEntidad(docId: String): ProfesorEntidad? {
        val numEmp = (this["numeroEmpleado"] as? String)?.ifBlank { null } ?: docId
        val nombres = this["nombres"] as? String ?: return null
        return ProfesorEntidad(
            numeroEmpleado = numEmp,
            nombres = nombres,
            apellidoMaterno = this["apellidoMaterno"] as? String ?: "",
            apellidoPaterno = this["apellidoPaterno"] as? String ?: "",
            correo = this["correo"] as? String ?: "",
            telefono = this["telefono"] as? String ?: "",
            materias = this["materias"] as? String ?: "",
            activo = this["activo"] as? Boolean ?: true,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun TutorEntidad.aMapa(): Map<String, Any> = mapOf(
        "correo" to correo,
        "nombres" to nombres,
        "apellidoMaterno" to apellidoMaterno,
        "apellidoPaterno" to apellidoPaterno,
        "telefono" to telefono,
        "usuario" to usuario,
        "matriculasAlumnos" to matriculasAlumnos,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aTutorEntidad(docId: String): TutorEntidad? {
        val correoDoc = (this["correo"] as? String)?.ifBlank { null } ?: docId
        val nombresDoc = this["nombres"] as? String ?: ""
        val usuarioDoc = this["usuario"] as? String ?: correoDoc
        if (correoDoc.isBlank() && nombresDoc.isBlank() && usuarioDoc.isBlank()) return null

        @Suppress("UNCHECKED_CAST")
        val matriculas = (this["matriculasAlumnos"] as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()

        return TutorEntidad(
            correo = correoDoc,
            nombres = nombresDoc,
            apellidoMaterno = this["apellidoMaterno"] as? String ?: "",
            apellidoPaterno = this["apellidoPaterno"] as? String ?: "",
            telefono = this["telefono"] as? String ?: "",
            usuario = usuarioDoc,
            matriculasAlumnos = matriculas,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun GrupoEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "profesores" to profesores,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aGrupoEntidad(docId: String): GrupoEntidad {
        val nombreGrupo = (this["grupo"] as? String)?.ifBlank { null } ?: docId
        @Suppress("UNCHECKED_CAST")
        val listaProfes = (this["profesores"] as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()
        return GrupoEntidad(
            grupo = nombreGrupo,
            profesores = listaProfes,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun AsistenciaEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "fecha" to fecha,
        "matriculaAlumno" to matriculaAlumno,
        "estado" to estado,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aAsistenciaEntidad(docId: String): AsistenciaEntidad? {
        val matricula = (this["matriculaAlumno"] as? String).orEmpty().trim()
        if (matricula.isEmpty()) return null
        return AsistenciaEntidad(
            grupo = (this["grupo"] as? String).orEmpty().trim(),
            fecha = (this["fecha"] as? String).orEmpty().trim(),
            matriculaAlumno = matricula,
            estado = (this["estado"] as? String).orEmpty().trim().ifBlank { "Presente" },
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun CalificacionEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "parcial" to parcial,
        "matriculaAlumno" to matriculaAlumno,
        "nota" to nota,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aCalificacionEntidad(docId: String): CalificacionEntidad? {
        val matricula = (this["matriculaAlumno"] as? String).orEmpty().trim()
        if (matricula.isEmpty()) return null
        return CalificacionEntidad(
            grupo = (this["grupo"] as? String).orEmpty().trim(),
            parcial = (this["parcial"] as? String).orEmpty().trim(),
            matriculaAlumno = matricula,
            nota = (this["nota"] as? String).orEmpty().trim(),
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun ReporteActividadEntidad.aMapa(): Map<String, Any> = mapOf(
        "tipo" to tipo,
        "alumnoNombre" to alumnoNombre,
        "titulo" to titulo,
        "observaciones" to observaciones,
        "fechaRegistro" to fechaRegistro,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aReporteActividadEntidad(docId: String): ReporteActividadEntidad? {
        val tipoDoc = (this["tipo"] as? String).orEmpty().trim()
        val obsDoc = (this["observaciones"] as? String).orEmpty().trim()
        if (tipoDoc.isEmpty() && obsDoc.isEmpty()) return null

        val fechaDoc = (this["fechaRegistro"] as? Number)?.toLong()
            ?: docId.substringBefore("_").toLongOrNull()
            ?: System.currentTimeMillis()

        return ReporteActividadEntidad(
            tipo = tipoDoc.ifBlank { "Reporte" },
            alumnoNombre = (this["alumnoNombre"] as? String).orEmpty().trim(),
            titulo = (this["titulo"] as? String).orEmpty().trim(),
            observaciones = obsDoc,
            fechaRegistro = fechaDoc,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong() ?: fechaDoc,
            pendienteSync = false
        )
    }

    private fun RecadoGrupalEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "asunto" to asunto,
        "mensaje" to mensaje,
        "fechaEnvio" to fechaEnvio,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aRecadoGrupalEntidad(docId: String): RecadoGrupalEntidad? {
        val asuntoDoc = (this["asunto"] as? String).orEmpty().trim()
        val mensajeDoc = (this["mensaje"] as? String).orEmpty().trim()
        if (asuntoDoc.isEmpty() && mensajeDoc.isEmpty()) return null

        val fechaDoc = (this["fechaEnvio"] as? Number)?.toLong()
            ?: docId.substringAfterLast("_", "").toLongOrNull()
            ?: System.currentTimeMillis()

        val grupoDoc = (this["grupo"] as? String).orEmpty().trim().ifBlank {
            docId.substringBeforeLast("_", "").ifBlank { "General" }
        }

        return RecadoGrupalEntidad(
            grupo = grupoDoc,
            asunto = asuntoDoc,
            mensaje = mensajeDoc,
            fechaEnvio = fechaDoc,
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong() ?: fechaDoc,
            pendienteSync = false
        )
    }

    private fun JuntaTutorEntidad.aMapa(): Map<String, Any> = mapOf(
        "titulo" to titulo,
        "grupo" to grupo,
        "fechaHora" to fechaHora,
        "aula" to aula,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aJuntaTutorEntidad(docId: String): JuntaTutorEntidad? {
        val tituloDoc = (this["titulo"] as? String).orEmpty().trim()
        val grupoDoc = (this["grupo"] as? String).orEmpty().trim()
        val fechaHoraDoc = (this["fechaHora"] as? String).orEmpty().trim()
        if (tituloDoc.isEmpty() && grupoDoc.isEmpty() && fechaHoraDoc.isEmpty()) return null

        return JuntaTutorEntidad(
            titulo = tituloDoc.ifBlank { "Junta de tutores" },
            grupo = grupoDoc.ifBlank { docId.substringBefore("_", "") },
            fechaHora = fechaHoraDoc,
            aula = (this["aula"] as? String).orEmpty().trim(),
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun CitaTutorEntidad.aMapa(): Map<String, Any> = mapOf(
        "tutor" to tutor,
        "alumno" to alumno,
        "motivo" to motivo,
        "horarioSolicitado" to horarioSolicitado,
        "estado" to estado,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun Map<String, Any>.aCitaTutorEntidad(docId: String): CitaTutorEntidad? {
        val alumnoDoc = (this["alumno"] as? String).orEmpty().trim()
        val horarioDoc = (this["horarioSolicitado"] as? String).orEmpty().trim()
        if (alumnoDoc.isEmpty() && horarioDoc.isEmpty()) return null

        return CitaTutorEntidad(
            tutor = (this["tutor"] as? String).orEmpty().trim(),
            alumno = alumnoDoc.ifBlank { docId.substringBefore("_", "") },
            motivo = (this["motivo"] as? String).orEmpty().trim(),
            horarioSolicitado = horarioDoc,
            estado = (this["estado"] as? String).orEmpty().trim().ifBlank { "Pendiente" },
            ultimaActualizacion = (this["ultimaActualizacion"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            pendienteSync = false
        )
    }

    private fun parseRol(valor: Any?): RolUsuario =
        RolUsuario.entries.firstOrNull { it.name.equals(valor?.toString(), ignoreCase = true) }
            ?: RolUsuario.entries.first()
}