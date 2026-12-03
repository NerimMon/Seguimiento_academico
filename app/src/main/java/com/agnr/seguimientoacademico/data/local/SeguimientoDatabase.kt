package com.agnr.seguimientoacademico.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.agnr.seguimientoacademico.RolUsuario
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UsuarioEntidad::class,
        AlumnoEntidad::class,
        ProfesorEntidad::class,
        GrupoEntidad::class,
        AsistenciaEntidad::class,
        CalificacionEntidad::class,
        ReporteActividadEntidad::class,
        RecadoGrupalEntidad::class,
        JuntaTutorEntidad::class,
        CitaTutorEntidad::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ConvertidoresRoom::class)
abstract class SeguimientoDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun alumnoDao(): AlumnoDao
    abstract fun profesorDao(): ProfesorDao
    abstract fun grupoDao(): GrupoDao
    abstract fun operacionProfesorDao(): OperacionProfesorDao

    companion object {
        @Volatile
        private var INSTANCIA: SeguimientoDatabase? = null

        fun obtenerInstancia(context: Context): SeguimientoDatabase {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    SeguimientoDatabase::class.java,
                    "seguimiento_academico.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCIA?.let { base ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    poblarDatosIniciales(base)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }

        private suspend fun poblarDatosIniciales(db: SeguimientoDatabase) {
            db.usuarioDao().insertarTodos(
                listOf(
                    UsuarioEntidad(
                        usuario = "padre1",
                        contrasena = "123",
                        rol = RolUsuario.PADRE_DE_FAMILIA,
                        nombre = "Carlos Mendoza",
                        puesto = "Padre de familia"
                    ),
                    UsuarioEntidad(
                        usuario = "padre2",
                        contrasena = "123",
                        rol = RolUsuario.PADRE_DE_FAMILIA,
                        nombre = "Ana Ruiz",
                        puesto = "Madre de familia"
                    ),
                    UsuarioEntidad(
                        usuario = "maestro1",
                        contrasena = "123",
                        rol = RolUsuario.MAESTRO,
                        nombre = "Laura Ramírez",
                        puesto = "Maestro"
                    ),
                    UsuarioEntidad(
                        usuario = "director1",
                        contrasena = "123",
                        rol = RolUsuario.DIRECTOR,
                        nombre = "Roberto Guzmán",
                        puesto = "Director"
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
                        grado = "3A"
                    ),
                    AlumnoEntidad(
                        matricula = "2026002",
                        nombres = "Mateo",
                        apellidoMaterno = "Hernández",
                        apellidoPaterno = "Ruiz",
                        fechaNacimiento = "22/09/2013",
                        correoTutor = "ana.ruiz@correo.com",
                        grado = "4B"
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
                        materias = "Matemáticas, Ciencias"
                    )
                )
            )

            db.grupoDao().insertarTodos(
                listOf(
                    GrupoEntidad(
                        grupo = "3A",
                        profesores = listOf("Laura Ramírez Gómez")
                    ),
                    GrupoEntidad(
                        grupo = "4B",
                        profesores = listOf("Laura Ramírez Gómez")
                    )
                )
            )

            db.operacionProfesorDao().insertarJunta(
                JuntaTutorEntidad(
                    titulo = "Entrega de boletas y seguimiento del 1er parcial",
                    grupo = "Grupo 3A",
                    fechaHora = "28/11/2026 · 08:30 hrs",
                    aula = "Salón 12"
                )
            )

            db.operacionProfesorDao().upsertCita(
                CitaTutorEntidad(
                    tutor = "Carlos Mendoza",
                    alumno = "Sofía López Mendoza (3A)",
                    motivo = "Revisión de avance en matemáticas",
                    horarioSolicitado = "Jueves 26/11 · 13:30 hrs"
                )
            )
        }
    }
}