package com.agnr.seguimientoacademico.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.agnr.seguimientoacademico.RolUsuario
import com.agnr.seguimientoacademico.data.repository.SeguimientoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        UsuarioEntidad::class,
        AlumnoEntidad::class,
        ProfesorEntidad::class,
        TutorEntidad::class,
        GrupoEntidad::class,
        AsistenciaEntidad::class,
        CalificacionEntidad::class,
        ReporteActividadEntidad::class,
        RecadoGrupalEntidad::class,
        JuntaTutorEntidad::class,
        CitaTutorEntidad::class,
        AvisoGeneralEntidad::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(ConvertidoresRoom::class)
abstract class SeguimientoDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun alumnoDao(): AlumnoDao
    abstract fun profesorDao(): ProfesorDao
    abstract fun tutorDao(): TutorDao
    abstract fun grupoDao(): GrupoDao
    abstract fun operacionProfesorDao(): OperacionProfesorDao
    abstract fun avisoGeneralDao(): AvisoGeneralDao

    companion object {
        private const val TAG = "SeguimientoDatabase"
        private val seedMutex = Mutex()
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        @Volatile
        private var INSTANCIA: SeguimientoDatabase? = null

        fun obtenerInstancia(context: Context): SeguimientoDatabase {
            return INSTANCIA ?: synchronized(this) {
                INSTANCIA ?: run {
                    lateinit var nuevaInstancia: SeguimientoDatabase
                    nuevaInstancia = Room.databaseBuilder(
                        context.applicationContext,
                        SeguimientoDatabase::class.java,
                        "seguimiento_academico.db"
                    )
                        .fallbackToDestructiveMigration()
                        .addCallback(object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                dbScope.launch {
                                    asegurarDatosIniciales(nuevaInstancia, subirAFirestore = true)
                                }
                            }
                        })
                        .build()
                    INSTANCIA = nuevaInstancia
                    nuevaInstancia
                }
            }
        }

        suspend fun asegurarDatosIniciales(
            db: SeguimientoDatabase,
            subirAFirestore: Boolean = true
        ) {
            seedMutex.withLock {
                val usuariosActuales = db.usuarioDao().observarUsuarios().first()
                if (usuariosActuales.isEmpty()) {
                    poblarDatosIniciales(db, subirAFirestore = subirAFirestore)
                } else if (subirAFirestore) {
                    subirInstanciaAFirestore(db)
                }
            }
        }

        suspend fun subirInstanciaAFirestore(db: SeguimientoDatabase) {
            try {
                val repo = SeguimientoRepository(db)
                repo.subirDatosActualesAFirestore().getOrThrow()
            } catch (e: Exception) {
                Log.w(TAG, "No se pudo subir la instancia a Firestore (sin red o pendiente)", e)
            }
        }

        suspend fun poblarDatosIniciales(
            db: SeguimientoDatabase,
            subirAFirestore: Boolean = true
        ) {
            val marcaPendiente = true

            db.usuarioDao().insertarTodos(
                listOf(
                    UsuarioEntidad(
                        usuario = "padre1",
                        contrasena = "123",
                        rol = RolUsuario.PADRE_DE_FAMILIA,
                        nombre = "Carlos Mendoza",
                        puesto = "Padre de familia",
                        pendienteSync = marcaPendiente
                    ),
                    UsuarioEntidad(
                        usuario = "padre2",
                        contrasena = "123",
                        rol = RolUsuario.PADRE_DE_FAMILIA,
                        nombre = "Ana Ruiz",
                        puesto = "Madre de familia",
                        pendienteSync = marcaPendiente
                    ),
                    UsuarioEntidad(
                        usuario = "maestro1",
                        contrasena = "123",
                        rol = RolUsuario.MAESTRO,
                        nombre = "Laura Ramírez",
                        puesto = "Maestro",
                        pendienteSync = marcaPendiente
                    ),
                    UsuarioEntidad(
                        usuario = "director1",
                        contrasena = "123",
                        rol = RolUsuario.DIRECTOR,
                        nombre = "Roberto Guzmán",
                        puesto = "Director",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.alumnoDao().insertarTodos(
                listOf(
                    AlumnoEntidad(
                        matricula = "2026001",
                        nombres = "Sofía",
                        apellidoMaterno = "López",
                        apellidoPaterno = "Mendoza",
                        fechaNacimiento = "14/05/2014",
                        correoTutor = "carlos.mendoza@correo.com",
                        grado = "3A",
                        pendienteSync = marcaPendiente
                    ),
                    AlumnoEntidad(
                        matricula = "2026002",
                        nombres = "Mateo",
                        apellidoMaterno = "Hernández",
                        apellidoPaterno = "Ruiz",
                        fechaNacimiento = "22/09/2013",
                        correoTutor = "ana.ruiz@correo.com",
                        grado = "4B",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.profesorDao().insertarTodos(
                listOf(
                    ProfesorEntidad(
                        numeroEmpleado = "EMP-101",
                        nombres = "Laura",
                        apellidoMaterno = "Gómez",
                        apellidoPaterno = "Ramírez",
                        correo = "laura.ramirez@escuela.edu.mx",
                        telefono = "5512345678",
                        materias = "Matemáticas, Ciencias",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.tutorDao().insertarTodos(
                listOf(
                    TutorEntidad(
                        correo = "carlos.mendoza@correo.com",
                        nombres = "Carlos",
                        apellidoMaterno = "Gómez",
                        apellidoPaterno = "Mendoza",
                        telefono = "5523456789",
                        usuario = "padre1",
                        matriculasAlumnos = listOf("2026001"),
                        pendienteSync = marcaPendiente
                    ),
                    TutorEntidad(
                        correo = "ana.ruiz@correo.com",
                        nombres = "Ana",
                        apellidoMaterno = "Pérez",
                        apellidoPaterno = "Ruiz",
                        telefono = "5534567890",
                        usuario = "padre2",
                        matriculasAlumnos = listOf("2026002"),
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.grupoDao().insertarTodos(
                listOf(
                    GrupoEntidad(
                        grupo = "3A",
                        profesores = listOf("Laura Ramírez Gómez"),
                        pendienteSync = marcaPendiente
                    ),
                    GrupoEntidad(
                        grupo = "4B",
                        profesores = listOf("Laura Ramírez Gómez"),
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.operacionProfesorDao().insertarAsistencias(
                listOf(
                    AsistenciaEntidad(
                        grupo = "3A",
                        fecha = "25/11/2026",
                        matriculaAlumno = "2026001",
                        estado = "PRESENTE",
                        pendienteSync = marcaPendiente
                    ),
                    AsistenciaEntidad(
                        grupo = "4B",
                        fecha = "25/11/2026",
                        matriculaAlumno = "2026002",
                        estado = "PRESENTE",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.operacionProfesorDao().insertarCalificaciones(
                listOf(
                    CalificacionEntidad(
                        grupo = "3A",
                        parcial = "Parcial 1",
                        matriculaAlumno = "2026001",
                        nota = "9.5",
                        pendienteSync = marcaPendiente
                    ),
                    CalificacionEntidad(
                        grupo = "4B",
                        parcial = "Parcial 1",
                        matriculaAlumno = "2026002",
                        nota = "9.0",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            db.operacionProfesorDao().insertarJunta(
                JuntaTutorEntidad(
                    titulo = "Entrega de boletas y seguimiento del 1er parcial",
                    grupo = "3A",
                    fechaHora = "28/11/2026 · 08:30 hrs",
                    aula = "Salón 12",
                    pendienteSync = marcaPendiente
                )
            )

            db.operacionProfesorDao().upsertCita(
                CitaTutorEntidad(
                    tutor = "Carlos Mendoza",
                    alumno = "Sofía López Mendoza (3A)",
                    motivo = "Revisión de avance en matemáticas",
                    horarioSolicitado = "Jueves 26/11 · 13:30 hrs",
                    estado = "Pendiente",
                    pendienteSync = marcaPendiente
                )
            )

            db.avisoGeneralDao().insertarTodos(
                listOf(
                    AvisoGeneralEntidad(
                        titulo = "Bienvenida al ciclo escolar y avisos generales",
                        mensaje = "Recuerden revisar las fechas de juntas y entregas académicas en la aplicación.",
                        destinatarios = "Todos",
                        autor = "Roberto Guzmán (Director)",
                        pendienteSync = marcaPendiente
                    )
                )
            )

            if (subirAFirestore) {
                subirInstanciaAFirestore(db)
            }
        }
    }
}