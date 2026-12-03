package com.agnr.seguimientoacademico

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.agnr.seguimientoacademico.data.local.AlumnoEntidad
import com.agnr.seguimientoacademico.data.local.AsistenciaEntidad
import com.agnr.seguimientoacademico.data.local.CalificacionEntidad
import com.agnr.seguimientoacademico.data.local.GrupoEntidad
import com.agnr.seguimientoacademico.data.local.ProfesorEntidad
import com.agnr.seguimientoacademico.data.local.SeguimientoDatabase
import com.agnr.seguimientoacademico.data.repository.SeguimientoRepository
import com.agnr.seguimientoacademico.profesores.EstadoAsistencia
import com.agnr.seguimientoacademico.profesores.GrupoProfesor
import com.agnr.seguimientoacademico.profesores.PantallaProfesorAsistencia
import com.agnr.seguimientoacademico.profesores.PantallaProfesorCalificaciones
import com.agnr.seguimientoacademico.profesores.PantallaProfesorCitasPendientes
import com.agnr.seguimientoacademico.profesores.PantallaProfesorInicio
import com.agnr.seguimientoacademico.profesores.PantallaProfesorJuntasTutores
import com.agnr.seguimientoacademico.profesores.PantallaProfesorMensajesPadres
import com.agnr.seguimientoacademico.profesores.PantallaProfesorRecadoGrupal
import com.agnr.seguimientoacademico.profesores.PantallaProfesorReporteActividad
import com.agnr.seguimientoacademico.profesores.RegistroAsistenciaHistorial
import com.agnr.seguimientoacademico.profesores.RutaProfesor
import com.agnr.seguimientoacademico.tutores.PantallaTutorAnuncios
import com.agnr.seguimientoacademico.tutores.PantallaTutorCalificaciones
import com.agnr.seguimientoacademico.tutores.PantallaTutorReportes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = SeguimientoDatabase.obtenerInstancia(applicationContext)
        val repositorio = SeguimientoRepository(db)

        setContent {
            AppSeguimientoAcademico(
                repositorio = repositorio,
                onDispararSubidaInicial = {
                    lifecycleScope.launch(Dispatchers.IO) {
                        repositorio.subirDatosActualesAFirestore()
                    }
                }
            )
        }
    }
}

@Composable
private fun AppSeguimientoAcademico(
    repositorio: SeguimientoRepository,
    onDispararSubidaInicial: () -> Unit
) {
    var usuarioActual by remember { mutableStateOf<UsuarioLocal?>(null) }
    var rutaActual by remember { mutableStateOf(RutaPantalla.LOGIN) }
    var rutaTutor by remember { mutableStateOf(RutaTutor.INICIO) }
    var rutaProfesor by remember { mutableStateOf(RutaProfesor.INICIO) }
    var grupoSeleccionado by remember { mutableStateOf<GrupoProfesor?>(null) }
    var profesorSeleccionado by remember {
        mutableStateOf(
            ProfesorTutorInfo(
                nombre = "",
                materia = "",
                grupo = "",
                turno = "Matutino"
            )
        )
    }
    var subidaInicialEjecutada by remember { mutableStateOf(false) }

    val alumnosRoom by repositorio.observarAlumnos().collectAsState(initial = emptyList())
    val profesoresRoom by repositorio.observarProfesores().collectAsState(initial = emptyList())
    val gruposRoom by repositorio.observarGrupos().collectAsState(initial = emptyList())
    val reportesRoom by repositorio.observarReportes().collectAsState(initial = emptyList())
    val recadosRoom by repositorio.observarRecados().collectAsState(initial = emptyList())

    LaunchedEffect(usuarioActual?.usuario) {
        if (usuarioActual != null && !subidaInicialEjecutada) {
            subidaInicialEjecutada = true
            onDispararSubidaInicial()
        }
    }

    LaunchedEffect(usuarioActual?.rol, rutaActual, rutaProfesor) {
        if (usuarioActual != null) {
            repositorio.sincronizarProfesores()
            repositorio.sincronizarAlumnos()
            repositorio.sincronizarGrupos()
        }
    }

    val listaAlumnos = remember(alumnosRoom) {
        alumnosRoom.map {
            AlumnoLocal(
                matricula = it.matricula,
                nombres = it.nombres,
                apellidoMaterno = it.apellidoMaterno,
                apellidoPaterno = it.apellidoPaterno,
                fechaNacimiento = it.fechaNacimiento,
                correoTutor = it.correoTutor,
                grado = it.grado
            )
        }
    }

    val listaProfesores = remember(profesoresRoom) {
        profesoresRoom.map {
            ProfesorLocal(
                nombres = it.nombres,
                apellidoMaterno = it.apellidoMaterno,
                apellidoPaterno = it.apellidoPaterno,
                correo = it.correo,
                telefono = it.telefono,
                numeroEmpleado = it.numeroEmpleado,
                materias = it.materias
            )
        }
    }

    val listaGrupos = remember(gruposRoom) {
        gruposRoom.map {
            GrupoLocal(
                grupo = it.grupo,
                profesores = it.profesores
            )
        }
    }

    val cerrarSesion = {
        usuarioActual = null
        subidaInicialEjecutada = false
        rutaTutor = RutaTutor.INICIO
        rutaProfesor = RutaProfesor.INICIO
        grupoSeleccionado = null
        rutaActual = RutaPantalla.LOGIN
    }

    val manejarGestoAtras: () -> Unit = {
        when (usuarioActual?.rol) {
            RolUsuario.PADRE_DE_FAMILIA -> {
                when (rutaTutor) {
                    RutaTutor.INICIO -> cerrarSesion()
                    RutaTutor.DETALLE_PROFESOR -> rutaTutor = RutaTutor.PROFESORES
                    RutaTutor.SOLICITUD_ASESORIA,
                    RutaTutor.SOLICITUD_REUNION -> rutaTutor = RutaTutor.DETALLE_PROFESOR
                    else -> rutaTutor = RutaTutor.INICIO
                }
            }

            RolUsuario.MAESTRO -> {
                when (rutaProfesor) {
                    RutaProfesor.INICIO -> cerrarSesion()
                    else -> rutaProfesor = RutaProfesor.INICIO
                }
            }

            else -> {
                when (rutaActual) {
                    RutaPantalla.LOGIN -> Unit
                    RutaPantalla.MENU -> cerrarSesion()
                    else -> rutaActual = RutaPantalla.MENU
                }
            }
        }
    }

    BackHandler(enabled = rutaActual != RutaPantalla.LOGIN) {
        manejarGestoAtras()
    }

    if (rutaActual == RutaPantalla.LOGIN) {
        Pantalla1Login(
            onAutenticar = { usuarioIngresado, contrasenaIngresada ->
                val entidad = repositorio.autenticarUsuario(usuarioIngresado, contrasenaIngresada)
                entidad?.let {
                    UsuarioLocal(
                        usuario = it.usuario,
                        contrasena = it.contrasena,
                        rol = it.rol,
                        nombre = it.nombre,
                        puesto = it.puesto
                    )
                }
            },
            onLoginExitoso = { usuario ->
                usuarioActual = usuario
                rutaTutor = RutaTutor.INICIO
                rutaProfesor = RutaProfesor.INICIO
                rutaActual = when (usuario.rol) {
                    RolUsuario.DIRECTOR -> RutaPantalla.MENU
                    RolUsuario.PADRE_DE_FAMILIA -> RutaPantalla.MENU
                    RolUsuario.MAESTRO -> RutaPantalla.MENU
                }
            }
        )
    } else {
        ContenedorConMenuHamburguesa(
            usuario = usuarioActual,
            onCerrarSesion = cerrarSesion
        ) { abrirMenu ->
            when (usuarioActual?.rol) {
                RolUsuario.PADRE_DE_FAMILIA -> {
                    when (rutaTutor) {
                        RutaTutor.INICIO -> PantallaTutorInicio(
                            usuario = usuarioActual,
                            alumnos = listaAlumnos,
                            profesores = listaProfesores,
                            grupos = listaGrupos,
                            onSeleccionarProfesor = { profesorSeleccionado = it },
                            onNavegar = { rutaTutor = it },
                            onAbrirMenu = abrirMenu,
                            onCerrarSesion = cerrarSesion
                        )
                        RutaTutor.ALUMNO -> PantallaTutorAlumno(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.INICIO }
                        )
                        RutaTutor.PROFESORES -> PantallaTutorProfesores(
                            profesores = listaProfesores,
                            grupos = listaGrupos,
                            onSeleccionarProfesor = {
                                profesorSeleccionado = it
                                rutaTutor = RutaTutor.DETALLE_PROFESOR
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.INICIO }
                        )
                        RutaTutor.DETALLE_PROFESOR -> PantallaTutorDetalleProfesor(
                            profesor = profesorSeleccionado,
                            onSolicitarAsesoria = { rutaTutor = RutaTutor.SOLICITUD_ASESORIA },
                            onSolicitarReunion = { rutaTutor = RutaTutor.SOLICITUD_REUNION },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.PROFESORES }
                        )
                        RutaTutor.SOLICITUD_ASESORIA -> PantallaTutorSolicitudAsesoria(
                            profesor = profesorSeleccionado,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.DETALLE_PROFESOR }
                        )
                        RutaTutor.SOLICITUD_REUNION -> PantallaTutorSolicitudReunion(
                            profesor = profesorSeleccionado,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.DETALLE_PROFESOR }
                        )
                        RutaTutor.REPORTES -> PantallaTutorReportes(
                            usuario = usuarioActual,
                            alumnos = listaAlumnos,
                            reportes = reportesRoom,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.INICIO }
                        )
                        RutaTutor.ANUNCIOS -> PantallaTutorAnuncios(
                            recados = recadosRoom,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaTutor = RutaTutor.INICIO }
                        )
                        RutaTutor.CALIFICACIONES -> {
                            val alumnoTutor = listaAlumnos.firstOrNull {
                                usuarioActual?.usuario?.isNotBlank() == true &&
                                        it.correoTutor.contains(usuarioActual!!.usuario, ignoreCase = true)
                            } ?: listaAlumnos.firstOrNull()

                            val grupoCalificaciones = alumnoTutor?.grado?.takeIf { it.isNotBlank() }
                                ?: listaGrupos.firstOrNull()?.grupo
                                ?: "3A"

                            val calificacionesGrupo by produceState(
                                initialValue = emptyList<CalificacionEntidad>(),
                                grupoCalificaciones
                            ) {
                                value = repositorio.obtenerCalificacionesPorGrupo(grupoCalificaciones)
                            }

                            PantallaTutorCalificaciones(
                                usuario = usuarioActual,
                                alumnos = listaAlumnos,
                                calificaciones = calificacionesGrupo,
                                onAbrirMenu = abrirMenu,
                                onRegresar = { rutaTutor = RutaTutor.INICIO }
                            )
                        }
                    }
                }

                RolUsuario.MAESTRO -> {
                    when (rutaProfesor) {
                        RutaProfesor.INICIO -> PantallaProfesorInicio(
                            usuario = usuarioActual,
                            profesores = listaProfesores,
                            grupos = listaGrupos,
                            onNavegar = { rutaProfesor = it },
                            onGrupoClick = { grupo ->
                                grupoSeleccionado = grupo
                                rutaProfesor = RutaProfesor.ASISTENCIA
                            },
                            onAbrirMenu = abrirMenu,
                            onCerrarSesion = cerrarSesion
                        )
                        RutaProfesor.ASISTENCIA -> PantallaProfesorAsistencia(
                            grupos = listaGrupos,
                            alumnos = listaAlumnos,
                            grupoInicialNombre = grupoSeleccionado?.nombre,
                            onCargarAsistencia = { grupo, fecha ->
                                repositorio.obtenerAsistencias(grupo, fecha)
                                    .associate { entidad ->
                                        val estado = EstadoAsistencia.entries.firstOrNull {
                                            it.name.equals(entidad.estado, ignoreCase = true)
                                        } ?: EstadoAsistencia.PRESENTE
                                        entidad.matriculaAlumno to estado
                                    }
                            },
                            onCargarHistorialAsistencia = { grupo ->
                                repositorio.obtenerAsistenciasPorGrupo(grupo)
                                    .map { entidad ->
                                        val estado = EstadoAsistencia.entries.firstOrNull {
                                            it.name.equals(entidad.estado, ignoreCase = true)
                                        } ?: EstadoAsistencia.PRESENTE
                                        RegistroAsistenciaHistorial(
                                            fecha = entidad.fecha,
                                            matriculaAlumno = entidad.matriculaAlumno,
                                            estado = estado
                                        )
                                    }
                            },
                            onGuardarAsistencia = { grupo, fecha, estadosMap ->
                                val registros = estadosMap.map { (matricula, estado) ->
                                    AsistenciaEntidad(
                                        grupo = grupo,
                                        fecha = fecha,
                                        matriculaAlumno = matricula,
                                        estado = estado.name
                                    )
                                }
                                repositorio.guardarAsistencias(registros)
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.CALIFICACIONES -> PantallaProfesorCalificaciones(
                            grupos = listaGrupos,
                            alumnos = listaAlumnos,
                            onCargarCalificaciones = { grupo, parcial ->
                                repositorio.obtenerCalificaciones(grupo, parcial)
                                    .associate { it.matriculaAlumno to it.nota }
                            },
                            onGuardarCalificaciones = { grupo, parcial, notasMap ->
                                val registros = notasMap.map { (matricula, notaTexto) ->
                                    CalificacionEntidad(
                                        grupo = grupo,
                                        parcial = parcial,
                                        matriculaAlumno = matricula,
                                        nota = notaTexto
                                    )
                                }
                                repositorio.guardarCalificaciones(registros)
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.RECADO_GRUPAL -> PantallaProfesorRecadoGrupal(
                            grupos = listaGrupos,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.REPORTE_ACTIVIDAD -> PantallaProfesorReporteActividad(
                            alumnos = listaAlumnos,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.ANUNCIOS -> Pantalla2Avisos(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.MENSAJES_PADRES -> PantallaProfesorMensajesPadres(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.JUNTAS_TUTORES -> PantallaProfesorJuntasTutores(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                        RutaProfesor.CITAS_PENDIENTES -> PantallaProfesorCitasPendientes(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaProfesor = RutaProfesor.INICIO }
                        )
                    }
                }

                else -> {
                    when (rutaActual) {
                        RutaPantalla.PROXIMAMENTE -> PantallaProximamente(
                            usuario = usuarioActual,
                            onAbrirMenu = abrirMenu,
                            onCerrarSesion = cerrarSesion
                        )
                        RutaPantalla.MENU -> Pantalla3Menu(
                            onNavegar = { destino -> rutaActual = destino },
                            onAbrirMenu = abrirMenu,
                            onRegresar = cerrarSesion
                        )
                        RutaPantalla.AVISOS -> Pantalla2Avisos(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.REGISTRAR_PROFESOR -> Pantalla4RegistrarProfesor(
                            onGuardarProfesor = { prof ->
                                repositorio.guardarProfesor(
                                    ProfesorEntidad(
                                        numeroEmpleado = prof.numeroEmpleado,
                                        nombres = prof.nombres,
                                        apellidoMaterno = prof.apellidoMaterno,
                                        apellidoPaterno = prof.apellidoPaterno,
                                        correo = prof.correo,
                                        telefono = prof.telefono,
                                        materias = prof.materias,
                                        activo = true,
                                        pendienteSync = true
                                    )
                                )
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU },
                            onRegistrarClick = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.REGISTRAR_TUTOR -> Pantalla5RegistrarTutor(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU },
                            onRegistrarClick = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.REGISTRAR_ALUMNO -> Pantalla6RegistrarAlumno(
                            onGuardarAlumno = { alumno ->
                                repositorio.guardarAlumno(
                                    AlumnoEntidad(
                                        matricula = alumno.matricula,
                                        nombres = alumno.nombres,
                                        apellidoMaterno = alumno.apellidoMaterno,
                                        apellidoPaterno = alumno.apellidoPaterno,
                                        fechaNacimiento = alumno.fechaNacimiento,
                                        correoTutor = alumno.correoTutor,
                                        grado = alumno.grado,
                                        pendienteSync = true
                                    )
                                )
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU },
                            onRegistrarClick = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.REGISTRAR_GRUPO -> Pantalla6RegistrarGrupo(
                            onGuardarGrupo = { gpo ->
                                repositorio.guardarGrupo(
                                    GrupoEntidad(
                                        grupo = gpo.grupo,
                                        profesores = gpo.profesores,
                                        pendienteSync = true
                                    )
                                )
                            },
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU },
                            onRegistrarClick = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.NUEVO_ANUNCIO -> Pantalla6NuevoAnuncio(
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU },
                            onRegistrarClick = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.LISTADO_ALUMNOS -> PantallaListadoAlumnos(
                            alumnos = listaAlumnos,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.LISTADO_PROFESORES -> PantallaListadoProfesores(
                            profesores = listaProfesores,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.LISTADO_GRUPOS -> PantallaListadoGrupos(
                            grupos = listaGrupos,
                            onAbrirMenu = abrirMenu,
                            onRegresar = { rutaActual = RutaPantalla.MENU }
                        )
                        RutaPantalla.LOGIN -> Unit
                    }
                }
            }
        }
    }
}