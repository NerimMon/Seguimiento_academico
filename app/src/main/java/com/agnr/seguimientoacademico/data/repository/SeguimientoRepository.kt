package com.agnr.seguimientoacademico.data.repository

import android.util.Log
import com.agnr.seguimientoacademico.RolUsuario
import com.agnr.seguimientoacademico.data.local.AlumnoEntidad
import com.agnr.seguimientoacademico.data.local.AsistenciaEntidad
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

    // --- USUARIOS ---
    fun observarUsuarios(): Flow<List<UsuarioEntidad>> = usuarioDao.observarUsuarios()

    suspend fun autenticarUsuario(usuario: String, contrasena: String): UsuarioEntidad? =
        withContext(Dispatchers.IO) {
            usuarioDao.autenticar(usuario, contrasena)
        }

    suspend fun guardarUsuario(usuario: UsuarioEntidad): Boolean =
        withContext(Dispatchers.IO) {
            if (usuario.usuario.isBlank()) return@withContext false

            val local = usuario.copy(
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
                val pendientes = actuales.filter { it.pendienteSync }
                val idsPendientes = pendientes.map { it.usuario }.toSet()

                for (pendiente in pendientes) {
                    remote.upsertDocumento("usuarios", pendiente.usuario, pendiente.aMapa())
                    usuarioDao.insertar(pendiente.copy(pendienteSync = false))
                }

                val remotos = remote.obtenerDocumentos("usuarios")
                    .mapNotNull { (id, data) -> data.aUsuarioEntidad(id) }
                    .filterNot { it.usuario in idsPendientes }

                if (remotos.isNotEmpty()) {
                    usuarioDao.insertarTodos(remotos)
                }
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
                    remote.upsertDocumento("alumnos", alumno.matricula, alumno.aMapa())
                    alumnoDao.insertar(alumno.copy(pendienteSync = false))
                    Log.d(TAG, "Subido alumno ${alumno.matricula}")
                }

                val profesoresPendientes = profesorDao.obtenerPendientes()
                Log.d(TAG, "Profesores pendientes encontrados: ${profesoresPendientes.size}")
                for (profesor in profesoresPendientes) {
                    remote.upsertDocumento("profesores", profesor.numeroEmpleado, profesor.aMapa())
                    profesorDao.marcarSincronizado(profesor.numeroEmpleado)
                    Log.d(TAG, "Subido profesor ${profesor.numeroEmpleado}")
                }

                val tutoresPendientes = tutorDao.obtenerPendientes()
                Log.d(TAG, "Tutores pendientes encontrados: ${tutoresPendientes.size}")
                for (tutor in tutoresPendientes) {
                    remote.upsertDocumento("tutores", tutor.correo, tutor.aMapa())
                    tutorDao.marcarSincronizado(tutor.correo)
                    Log.d(TAG, "Subido tutor ${tutor.correo}")
                }

                val gruposPendientes = grupoDao.observarGrupos().first().filter { it.pendienteSync }
                Log.d(TAG, "Grupos pendientes encontrados: ${gruposPendientes.size}")
                for (grupo in gruposPendientes) {
                    remote.upsertDocumento("grupos", grupo.grupo, grupo.aMapa())
                    grupoDao.insertar(grupo.copy(pendienteSync = false))
                    Log.d(TAG, "Subido grupo ${grupo.grupo}")
                }

                val usuariosPendientes = usuarioDao.observarUsuarios().first().filter { it.pendienteSync }
                Log.d(TAG, "Usuarios pendientes encontrados: ${usuariosPendientes.size}")
                for (usuario in usuariosPendientes) {
                    remote.upsertDocumento("usuarios", usuario.usuario, usuario.aMapa())
                    usuarioDao.insertar(usuario.copy(pendienteSync = false))
                    Log.d(TAG, "Subido usuario ${usuario.usuario}")
                }

                Log.d(TAG, "Finalizó subirDatosActualesAFirestore() correctamente")
                Unit
            }.onFailure { error ->
                Log.e(TAG, "Error en subirDatosActualesAFirestore()", error)
            }
        }

    // --- ALUMNOS ---
    fun observarAlumnos(): Flow<List<AlumnoEntidad>> = alumnoDao.observarAlumnos()

    fun observarAlumnosPorGrado(grado: String): Flow<List<AlumnoEntidad>> =
        alumnoDao.observarAlumnosPorGrado(grado)

    suspend fun guardarAlumno(alumno: AlumnoEntidad): Boolean = withContext(Dispatchers.IO) {
        val local = alumno.copy(
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        alumnoDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("alumnos", local.matricula, local.aMapa())
            alumnoDao.insertar(local.copy(pendienteSync = false))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarAlumnos(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pendientes = alumnoDao.observarAlumnos().first().filter { it.pendienteSync }
            val idsPendientes = pendientes.map { it.matricula }.toSet()

            for (pendiente in pendientes) {
                remote.upsertDocumento("alumnos", pendiente.matricula, pendiente.aMapa())
                alumnoDao.insertar(pendiente.copy(pendienteSync = false))
            }

            val remotos = remote.obtenerDocumentos("alumnos")
                .mapNotNull { (id, data) -> data.aAlumnoEntidad(id) }
                .filterNot { it.matricula in idsPendientes }

            if (remotos.isNotEmpty()) {
                alumnoDao.insertarTodos(remotos)
            }
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarAlumnos()", error)
        }
    }

    // --- PROFESORES ---
    fun observarProfesores(): Flow<List<ProfesorEntidad>> = profesorDao.observarProfesores()

    suspend fun guardarProfesor(profesor: ProfesorEntidad): Boolean = withContext(Dispatchers.IO) {
        val local = profesor.copy(
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        profesorDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("profesores", local.numeroEmpleado, local.aMapa())
            profesorDao.marcarSincronizado(local.numeroEmpleado)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarProfesores(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pendientes = profesorDao.obtenerPendientes()
            val idsPendientes = pendientes.map { it.numeroEmpleado }.toSet()

            for (pendiente in pendientes) {
                remote.upsertDocumento("profesores", pendiente.numeroEmpleado, pendiente.aMapa())
                profesorDao.marcarSincronizado(pendiente.numeroEmpleado)
            }

            val remotos = remote.obtenerDocumentos("profesores")
                .mapNotNull { (id, data) -> data.aProfesorEntidad(id) }
                .filterNot { it.numeroEmpleado in idsPendientes }

            if (remotos.isNotEmpty()) {
                profesorDao.insertarTodos(remotos)
            }
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarProfesores()", error)
        }
    }

    // --- TUTORES ---
    fun observarTutores(): Flow<List<TutorEntidad>> = tutorDao.observarTutores()

    suspend fun guardarTutor(tutor: TutorEntidad): Boolean = withContext(Dispatchers.IO) {
        val idDoc = tutor.correo.trim().ifBlank { tutor.usuario.trim() }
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
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarTutores(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pendientes = tutorDao.obtenerPendientes()
            val idsPendientes = pendientes.map { it.correo }.toSet()

            for (pendiente in pendientes) {
                remote.upsertDocumento("tutores", pendiente.correo, pendiente.aMapa())
                tutorDao.marcarSincronizado(pendiente.correo)
            }

            val remotos = remote.obtenerDocumentos("tutores")
                .mapNotNull { (id, data) -> data.aTutorEntidad(id) }
                .filterNot { it.correo in idsPendientes }

            if (remotos.isNotEmpty()) {
                tutorDao.insertarTodos(remotos)
            }
        }.onFailure { error ->
            Log.e(TAG, "Error en sincronizarTutores()", error)
        }
    }

    // --- GRUPOS ---
    fun observarGrupos(): Flow<List<GrupoEntidad>> = grupoDao.observarGrupos()

    suspend fun guardarGrupo(grupo: GrupoEntidad): Boolean = withContext(Dispatchers.IO) {
        val local = grupo.copy(
            ultimaActualizacion = System.currentTimeMillis(),
            pendienteSync = true
        )
        grupoDao.insertar(local)

        return@withContext try {
            remote.upsertDocumento("grupos", local.grupo, local.aMapa())
            grupoDao.insertar(local.copy(pendienteSync = false))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun sincronizarGrupos(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val pendientes = grupoDao.observarGrupos().first().filter { it.pendienteSync }
            val idsPendientes = pendientes.map { it.grupo }.toSet()

            for (pendiente in pendientes) {
                remote.upsertDocumento("grupos", pendiente.grupo, pendiente.aMapa())
                grupoDao.insertar(pendiente.copy(pendienteSync = false))
            }

            val remotos = remote.obtenerDocumentos("grupos")
                .mapNotNull { (id, data) -> data.aGrupoEntidad(id) }
                .filterNot { it.grupo in idsPendientes }

            if (remotos.isNotEmpty()) {
                grupoDao.insertarTodos(remotos)
            }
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
                    val docId = "${item.grupo}_${item.fecha}_${item.matriculaAlumno}"
                    remote.upsertDocumento("asistencias", docId, item.aMapa())
                }
                operacionDao.insertarAsistencias(locales.map { it.copy(pendienteSync = false) })
                true
            } catch (_: Exception) {
                false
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
                    val docId = "${item.grupo}_${item.parcial}_${item.matriculaAlumno}"
                    remote.upsertDocumento("calificaciones", docId, item.aMapa())
                }
                operacionDao.insertarCalificaciones(locales.map { it.copy(pendienteSync = false) })
                true
            } catch (_: Exception) {
                false
            }
        }

    fun observarReportes(): Flow<List<ReporteActividadEntidad>> = operacionDao.observarReportes()

    suspend fun guardarReporte(reporte: ReporteActividadEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = reporte.copy(pendienteSync = true)
            operacionDao.insertarReporte(local)

            return@withContext try {
                val docId = "${local.fechaRegistro}_${local.matriculaSafeId()}"
                remote.upsertDocumento("reportes_actividad", docId, local.aMapa())
                true
            } catch (_: Exception) {
                false
            }
        }

    fun observarRecados(): Flow<List<RecadoGrupalEntidad>> = operacionDao.observarRecados()

    suspend fun guardarRecado(recado: RecadoGrupalEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = recado.copy(pendienteSync = true)
            operacionDao.insertarRecado(local)

            return@withContext try {
                val docId = "${local.grupo}_${local.fechaEnvio}"
                remote.upsertDocumento("recados_grupales", docId, local.aMapa())
                true
            } catch (_: Exception) {
                false
            }
        }

    fun observarJuntas(): Flow<List<JuntaTutorEntidad>> = operacionDao.observarJuntas()

    suspend fun guardarJunta(junta: JuntaTutorEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = junta.copy(pendienteSync = true)
            operacionDao.insertarJunta(local)

            return@withContext try {
                val docId = "${local.grupo}_${local.fechaHora.claveSegura()}"
                remote.upsertDocumento("juntas_tutores", docId, local.aMapa())
                true
            } catch (_: Exception) {
                false
            }
        }

    fun observarCitas(): Flow<List<CitaTutorEntidad>> = operacionDao.observarCitas()

    suspend fun guardarCita(cita: CitaTutorEntidad): Boolean =
        withContext(Dispatchers.IO) {
            val local = cita.copy(pendienteSync = true)
            operacionDao.upsertCita(local)

            return@withContext try {
                val docId = "${local.alumno.claveSegura()}_${local.horarioSolicitado.claveSegura()}"
                remote.upsertDocumento("citas_tutores", docId, local.aMapa())
                operacionDao.upsertCita(local.copy(pendienteSync = false))
                true
            } catch (_: Exception) {
                false
            }
        }

    // --- MAPPERS ---
    private fun String.claveSegura(): String =
        trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)

    private fun ReporteActividadEntidad.matriculaSafeId(): String =
        alumnoNombre.claveSegura().ifBlank { "general" }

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

    private fun CalificacionEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "parcial" to parcial,
        "matriculaAlumno" to matriculaAlumno,
        "nota" to nota,
        "ultimaActualizacion" to ultimaActualizacion
    )

    private fun ReporteActividadEntidad.aMapa(): Map<String, Any> = mapOf(
        "tipo" to tipo,
        "alumnoNombre" to alumnoNombre,
        "titulo" to titulo,
        "observaciones" to observaciones,
        "fechaRegistro" to fechaRegistro
    )

    private fun RecadoGrupalEntidad.aMapa(): Map<String, Any> = mapOf(
        "grupo" to grupo,
        "asunto" to asunto,
        "mensaje" to mensaje,
        "fechaEnvio" to fechaEnvio
    )

    private fun JuntaTutorEntidad.aMapa(): Map<String, Any> = mapOf(
        "titulo" to titulo,
        "grupo" to grupo,
        "fechaHora" to fechaHora,
        "aula" to aula
    )

    private fun CitaTutorEntidad.aMapa(): Map<String, Any> = mapOf(
        "tutor" to tutor,
        "alumno" to alumno,
        "motivo" to motivo,
        "horarioSolicitado" to horarioSolicitado,
        "estado" to estado
    )

    private fun parseRol(valor: Any?): RolUsuario =
        RolUsuario.entries.firstOrNull { it.name.equals(valor?.toString(), ignoreCase = true) }
            ?: RolUsuario.entries.first()
}