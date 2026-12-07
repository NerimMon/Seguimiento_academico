package com.agnr.seguimientoacademico.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE LOWER(TRIM(usuario)) = LOWER(TRIM(:usuario)) AND contrasena = :contrasena LIMIT 1")
    suspend fun autenticar(usuario: String, contrasena: String): UsuarioEntidad?

    @Query("SELECT * FROM usuarios ORDER BY nombre ASC, usuario ASC")
    fun observarUsuarios(): Flow<List<UsuarioEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(usuario: UsuarioEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(usuarios: List<UsuarioEntidad>)

    @Query("SELECT * FROM usuarios WHERE pendienteSync = 1")
    suspend fun obtenerPendientes(): List<UsuarioEntidad>

    @Query("UPDATE usuarios SET pendienteSync = 0 WHERE usuario = :usuario")
    suspend fun marcarSincronizado(usuario: String)
}

@Dao
interface AlumnoDao {
    @Query("SELECT * FROM alumnos ORDER BY apellidoPaterno, nombres")
    fun observarAlumnos(): Flow<List<AlumnoEntidad>>

    @Query("SELECT * FROM alumnos WHERE grado = :grado ORDER BY apellidoPaterno, nombres")
    fun observarAlumnosPorGrado(grado: String): Flow<List<AlumnoEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(alumno: AlumnoEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(alumnos: List<AlumnoEntidad>)
}

@Dao
interface ProfesorDao {
    @Query("SELECT * FROM profesores ORDER BY apellidoPaterno, nombres")
    fun observarProfesores(): Flow<List<ProfesorEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(profesor: ProfesorEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(profesores: List<ProfesorEntidad>)

    @Query("SELECT * FROM profesores WHERE pendienteSync = 1")
    suspend fun obtenerPendientes(): List<ProfesorEntidad>

    @Query("UPDATE profesores SET pendienteSync = 0 WHERE numeroEmpleado = :numeroEmpleado")
    suspend fun marcarSincronizado(numeroEmpleado: String)
}

@Dao
interface TutorDao {
    @Query("SELECT * FROM tutores ORDER BY apellidoPaterno, nombres")
    fun observarTutores(): Flow<List<TutorEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(tutor: TutorEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(tutores: List<TutorEntidad>)

    @Query("SELECT * FROM tutores WHERE pendienteSync = 1")
    suspend fun obtenerPendientes(): List<TutorEntidad>

    @Query("UPDATE tutores SET pendienteSync = 0 WHERE correo = :correo")
    suspend fun marcarSincronizado(correo: String)
}

@Dao
interface GrupoDao {
    @Query("SELECT * FROM grupos ORDER BY grupo")
    fun observarGrupos(): Flow<List<GrupoEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(grupo: GrupoEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(grupos: List<GrupoEntidad>)

    @Query("DELETE FROM grupos WHERE grupo = :grupo")
    suspend fun eliminarGrupo(grupo: String)
}

@Dao
interface OperacionProfesorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAsistencias(registros: List<AsistenciaEntidad>)

    @Query("SELECT * FROM asistencias WHERE grupo = :grupo AND fecha = :fecha ORDER BY matriculaAlumno ASC")
    suspend fun obtenerAsistencias(grupo: String, fecha: String): List<AsistenciaEntidad>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCalificaciones(registros: List<CalificacionEntidad>)

    @Query("SELECT * FROM calificaciones WHERE grupo = :grupo AND parcial = :parcial ORDER BY matriculaAlumno ASC")
    suspend fun obtenerCalificaciones(grupo: String, parcial: String): List<CalificacionEntidad>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReporte(reporte: ReporteActividadEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReportes(reportes: List<ReporteActividadEntidad>)

    @Query("SELECT * FROM reportes_actividad ORDER BY fechaRegistro DESC, id DESC")
    fun observarReportes(): Flow<List<ReporteActividadEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecado(recado: RecadoGrupalEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRecados(recados: List<RecadoGrupalEntidad>)

    @Query("SELECT * FROM recados_grupales ORDER BY fechaEnvio DESC, id DESC")
    fun observarRecados(): Flow<List<RecadoGrupalEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarJunta(junta: JuntaTutorEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarJuntas(juntas: List<JuntaTutorEntidad>)

    @Query("SELECT * FROM juntas_tutores ORDER BY id DESC")
    fun observarJuntas(): Flow<List<JuntaTutorEntidad>>

    @Query("SELECT * FROM citas_tutores WHERE alumno = :alumno AND horarioSolicitado = :horario LIMIT 1")
    suspend fun obtenerCitaPorAlumnoYHorario(alumno: String, horario: String): CitaTutorEntidad?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCita(cita: CitaTutorEntidad)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarCitas(citas: List<CitaTutorEntidad>)

    @Query("SELECT * FROM citas_tutores ORDER BY id DESC")
    fun observarCitas(): Flow<List<CitaTutorEntidad>>

    @Query("SELECT * FROM asistencias WHERE grupo = :grupo ORDER BY fecha DESC, matriculaAlumno ASC")
    suspend fun obtenerAsistenciasPorGrupo(grupo: String): List<AsistenciaEntidad>

    @Query("SELECT * FROM calificaciones WHERE grupo = :grupo ORDER BY parcial ASC, matriculaAlumno ASC")
    suspend fun obtenerCalificacionesPorGrupo(grupo: String): List<CalificacionEntidad>
}

@Dao
interface AvisoGeneralDao {
    @Query("SELECT * FROM avisos_generales ORDER BY fechaPublicacion DESC, id DESC")
    fun observarAvisos(): Flow<List<AvisoGeneralEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(aviso: AvisoGeneralEntidad): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(avisos: List<AvisoGeneralEntidad>)

    @Query("SELECT * FROM avisos_generales WHERE pendienteSync = 1 ORDER BY fechaPublicacion ASC, id ASC")
    suspend fun obtenerPendientes(): List<AvisoGeneralEntidad>

    @Query("UPDATE avisos_generales SET pendienteSync = 0, ultimaActualizacion = :ultimaActualizacion WHERE id = :id")
    suspend fun marcarSincronizado(
        id: Long,
        ultimaActualizacion: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM avisos_generales WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}