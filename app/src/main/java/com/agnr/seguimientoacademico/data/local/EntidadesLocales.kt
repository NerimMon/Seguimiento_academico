package com.agnr.seguimientoacademico.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.agnr.seguimientoacademico.RolUsuario

@Entity(tableName = "usuarios")
data class UsuarioEntidad(
    @PrimaryKey val usuario: String,
    val contrasena: String,
    val rol: RolUsuario,
    val nombre: String,
    val puesto: String,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "alumnos",
    indices = [
        Index(value = ["grado"]),
        Index(value = ["correoTutor"])
    ]
)
data class AlumnoEntidad(
    @PrimaryKey val matricula: String,
    val nombres: String,
    val apellidoMaterno: String,
    val apellidoPaterno: String,
    val fechaNacimiento: String,
    val correoTutor: String,
    val grado: String,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(tableName = "profesores")
data class ProfesorEntidad(
    @PrimaryKey val numeroEmpleado: String,
    val nombres: String,
    val apellidoMaterno: String,
    val apellidoPaterno: String,
    val correo: String,
    val telefono: String,
    val materias: String,
    val activo: Boolean = true,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "tutores",
    indices = [Index(value = ["usuario"])]
)
data class TutorEntidad(
    @PrimaryKey val correo: String,
    val nombres: String,
    val apellidoMaterno: String,
    val apellidoPaterno: String,
    val telefono: String,
    val usuario: String,
    val matriculasAlumnos: List<String> = emptyList(),
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(tableName = "grupos")
data class GrupoEntidad(
    @PrimaryKey val grupo: String,
    val profesores: List<String>,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "asistencias",
    indices = [
        Index(value = ["grupo", "fecha", "matriculaAlumno"], unique = true),
        Index(value = ["matriculaAlumno"])
    ]
)
data class AsistenciaEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grupo: String,
    val fecha: String,
    val matriculaAlumno: String,
    val estado: String, // PRESENTE, RETARDO, FALTA, JUSTIFICADO
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "calificaciones",
    indices = [
        Index(value = ["grupo", "parcial", "matriculaAlumno"], unique = true),
        Index(value = ["matriculaAlumno"])
    ]
)
data class CalificacionEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grupo: String,
    val parcial: String,
    val matriculaAlumno: String,
    val nota: String,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "reportes_actividad",
    indices = [Index(value = ["fechaRegistro"])]
)
data class ReporteActividadEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    val alumnoNombre: String,
    val titulo: String,
    val observaciones: String,
    val fechaRegistro: Long = System.currentTimeMillis(),
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "recados_grupales",
    indices = [Index(value = ["grupo", "fechaEnvio"])]
)
data class RecadoGrupalEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grupo: String,
    val asunto: String,
    val mensaje: String,
    val fechaEnvio: Long = System.currentTimeMillis(),
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "juntas_tutores",
    indices = [Index(value = ["grupo"])]
)
data class JuntaTutorEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val grupo: String,
    val fechaHora: String,
    val aula: String,
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "citas_tutores",
    indices = [Index(value = ["alumno", "horarioSolicitado"], unique = true)]
)
data class CitaTutorEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tutor: String,
    val alumno: String,
    val motivo: String,
    val horarioSolicitado: String,
    val estado: String = "Pendiente",
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)

@Entity(
    tableName = "avisos_generales",
    indices = [
        Index(value = ["fechaPublicacion"]),
        Index(value = ["pendienteSync"])
    ]
)
data class AvisoGeneralEntidad(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val mensaje: String,
    val destinatarios: String = "Todos",
    val autor: String = "",
    val fechaPublicacion: Long = System.currentTimeMillis(),
    val ultimaActualizacion: Long = System.currentTimeMillis(),
    val pendienteSync: Boolean = true
)