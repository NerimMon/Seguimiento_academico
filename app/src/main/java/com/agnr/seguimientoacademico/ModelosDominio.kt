package com.agnr.seguimientoacademico

enum class RolUsuario {
    PADRE_DE_FAMILIA,
    MAESTRO,
    DIRECTOR
}

data class UsuarioLocal(
    val usuario: String = "",
    val contrasena: String = "",
    val rol: RolUsuario = RolUsuario.PADRE_DE_FAMILIA,
    val nombre: String = "",
    val puesto: String = ""
)

data class AlumnoLocal(
    val matricula: String = "",
    val nombres: String = "",
    val apellidoMaterno: String = "",
    val apellidoPaterno: String = "",
    val fechaNacimiento: String = "",
    val correoTutor: String = "",
    val grado: String = ""
) {
    fun nombreCompleto(): String =
        listOf(nombres, apellidoPaterno, apellidoMaterno)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifBlank { matricula }
}

data class ProfesorLocal(
    val nombres: String = "",
    val apellidoMaterno: String = "",
    val apellidoPaterno: String = "",
    val correo: String = "",
    val telefono: String = "",
    val numeroEmpleado: String = "",
    val materias: String = ""
) {
    fun nombreCompleto(): String =
        listOf(nombres, apellidoPaterno, apellidoMaterno)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifBlank { numeroEmpleado.ifBlank { correo } }
}

data class GrupoLocal(
    val grupo: String = "",
    val profesores: List<String> = emptyList()
)