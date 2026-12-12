package com.example.mpaz_neb.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.data.model.ResultadoDetalle
import com.example.mpaz_neb.data.model.ResumenActividad
import com.example.mpaz_neb.repository.ResultadoRepository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import retrofit2.HttpException

// ==========================================
// ESTADO DE LA PANTALLA
// ==========================================

data class ResultadosPersonalEstado(

    val cargando: Boolean = true,

    val error: String? = null,

    val resumen: ResumenActividad? = null,

    val resultados: List<ResultadoResponse> = emptyList(),

    val filtro: String = "TODOS",

    val detalle: ResultadoDetalle? = null,

    val cargandoDetalle: Boolean = false,

    val errorDetalle: String? = null,

    val guardandoEvaluacion: Boolean = false,

    val preguntaEvaluando: Long? = null,

    val errorEvaluacion: String? = null,

    val mensajeEvaluacion: String? = null
)

// ==========================================
// VIEWMODEL
// ==========================================

open class ResultadosPersonalViewModel @JvmOverloads constructor(

    private val repository: ResultadoRepository =
        ResultadoRepository()

) : ViewModel() {

    private val _estado =
        MutableStateFlow(ResultadosPersonalEstado())

    val estado: StateFlow<ResultadosPersonalEstado> =
        _estado.asStateFlow()

    private var trabajoCarga: Job? = null

    private var trabajoDetalle: Job? = null

    private var trabajoEvaluacion: Job? = null

    // ==========================================
    // CARGAR RESULTADOS
    // ==========================================

    fun cargarResultados(

        actividadId: Long,

        usuarioId: Long

    ) {

        if (_estado.value.guardandoEvaluacion) return

        trabajoCarga?.cancel()

        trabajoDetalle?.cancel()

        trabajoCarga = viewModelScope.launch {

            _estado.update {

                it.copy(

                    cargando = true,

                    error = null,

                    resumen = null,

                    resultados = emptyList(),

                    detalle = null,

                    cargandoDetalle = false,

                    errorDetalle = null,

                    errorEvaluacion = null,

                    mensajeEvaluacion = null
                )
            }

            try {

                val resumen = repository.obtenerResumen(

                    actividadId,

                    usuarioId
                )

                val resultados = repository.obtenerResultados(

                    actividadId,

                    usuarioId
                )

                _estado.update {

                    it.copy(

                        cargando = false,

                        resumen = resumen,

                        resultados = resultados
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.update {

                    it.copy(

                        cargando = false,

                        error = obtenerMensajeError(e)
                    )
                }
            }
        }
    }

    // ==========================================
    // CAMBIAR FILTRO
    // ==========================================

    fun cambiarFiltro(filtro: String) {

        if (

            filtro in listOf(

                "TODOS",

                "EVALUADA",

                "PENDIENTE"
            )
        ) {

            _estado.update {

                it.copy(filtro = filtro)
            }
        }
    }

    // ==========================================
    // CONSULTAR RESPUESTAS INDIVIDUALES
    // ==========================================

    fun cargarDetalle(

        resultadoId: Long,

        usuarioId: Long

    ) {

        if (_estado.value.guardandoEvaluacion) return

        trabajoDetalle?.cancel()

        trabajoDetalle = viewModelScope.launch {

            _estado.update {

                it.copy(

                    cargandoDetalle = true,

                    errorDetalle = null,

                    detalle = null,

                    errorEvaluacion = null,

                    mensajeEvaluacion = null
                )
            }

            try {

                val detalle = repository.obtenerDetalle(

                    resultadoId,

                    usuarioId
                )

                _estado.update {

                    it.copy(

                        cargandoDetalle = false,

                        detalle = detalle
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.update {

                    it.copy(

                        cargandoDetalle = false,

                        errorDetalle = obtenerMensajeError(e)
                    )
                }
            }
        }
    }

    // ==========================================
    // CERRAR DETALLE
    // ==========================================

    fun cerrarDetalle() {

        if (_estado.value.guardandoEvaluacion) return

        trabajoDetalle?.cancel()

        _estado.update {

            it.copy(

                detalle = null,

                cargandoDetalle = false,

                errorDetalle = null,

                errorEvaluacion = null,

                mensajeEvaluacion = null
            )
        }
    }

    // ==========================================
    // GUARDAR EVALUACIÓN DOCENTE
    // ==========================================

    fun evaluarRespuesta(

        resultadoId: Long,

        preguntaId: Long,

        docenteId: Long,

        rol: String,

        puntaje: Int,

        retroalimentacion: String

    ) {

        val estadoActual = _estado.value

        // ===== EVITAR ENVÍOS DUPLICADOS =====

        if (estadoActual.guardandoEvaluacion) return

        // ===== VALIDAR ROL =====

        if (rol != "DOCENTE") {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "Solo los docentes pueden evaluar respuestas.",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        // ===== VALIDAR RESULTADO =====

        val detalle = estadoActual.detalle

        if (

            detalle == null ||

            detalle.resultado.id != resultadoId

        ) {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "No se encontró el resultado seleccionado.",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        // ===== BUSCAR RESPUESTA =====

        val respuesta = detalle.respuestas.find {

            it.preguntaId == preguntaId
        }

        if (respuesta == null) {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "No se encontró la respuesta seleccionada.",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        // ===== VALIDAR TIPO DE PREGUNTA =====

        if (respuesta.tipo != "DESARROLLO") {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "Solo se pueden evaluar preguntas de desarrollo.",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        // ===== VALIDAR PUNTAJE =====

        if (

            respuesta.puntajeMaximo <= 0 ||

            puntaje !in 0..respuesta.puntajeMaximo

        ) {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "El puntaje debe estar entre 0 y " +
                                respuesta.puntajeMaximo + ".",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        // ===== VALIDAR RETROALIMENTACIÓN =====

        val comentario = retroalimentacion.trim()

        if (comentario.length > 1000) {

            _estado.update {

                it.copy(

                    errorEvaluacion =
                        "La retroalimentación no puede superar " +
                                "los 1000 caracteres.",

                    mensajeEvaluacion = null
                )
            }

            return
        }

        val actividadId = detalle.resultado.actividadId

        trabajoCarga?.cancel()

        trabajoDetalle?.cancel()

        // ===== BLOQUEAR ENVÍOS SIMULTÁNEOS =====

        _estado.update {

            it.copy(

                guardandoEvaluacion = true,

                preguntaEvaluando = preguntaId,

                errorEvaluacion = null,

                mensajeEvaluacion = null
            )
        }

        trabajoEvaluacion = viewModelScope.launch {

            try {

                // ===== ENVIAR EVALUACIÓN =====

                val evaluacion = repository.evaluarRespuesta(

                    resultadoId = resultadoId,

                    preguntaId = preguntaId,

                    docenteId = docenteId,

                    puntaje = puntaje,

                    retroalimentacion = comentario
                )

                // ===== ACTUALIZIZAR RESULTADO LOCAL =====

                val resultadoActualizado =
                    detalle.resultado.copy(

                        puntajeObtenido =
                            evaluacion.puntajeObtenido,

                        puntajeMaximo =
                            evaluacion.puntajeMaximo,

                        estado =
                            evaluacion.estado
                    )

                val respuestasActualizadas =
                    detalle.respuestas.map { respuestaActual ->

                        if (

                            respuestaActual.preguntaId ==
                            preguntaId

                        ) {

                            respuestaActual.copy(

                                correcta =
                                    evaluacion.correcta,

                                puntajeObtenido =
                                    evaluacion.puntajePregunta,

                                retroalimentacion =
                                    evaluacion.retroalimentacion,

                                revisada =
                                    evaluacion.revisada
                            )

                        } else {

                            respuestaActual
                        }
                    }

                val detalleActualizado = ResultadoDetalle(

                    resultado = resultadoActualizado,

                    respuestas = respuestasActualizadas
                )

                _estado.update { actual ->

                    actual.copy(

                        detalle = detalleActualizado,

                        resultados = actual.resultados.map {

                            if (it.id == resultadoId) {

                                resultadoActualizado

                            } else {

                                it
                            }
                        },

                        mensajeEvaluacion =
                            evaluacion.mensaje
                    )
                }

                // ===== RECARGAR DATOS DEL SERVIDOR =====

                try {

                    val nuevoDetalle =
                        repository.obtenerDetalle(

                            resultadoId,

                            docenteId
                        )

                    val nuevoResumen =
                        repository.obtenerResumen(

                            actividadId,

                            docenteId
                        )

                    val nuevosResultados =
                        repository.obtenerResultados(

                            actividadId,

                            docenteId
                        )

                    _estado.update {

                        it.copy(

                            detalle = nuevoDetalle,

                            resumen = nuevoResumen,

                            resultados = nuevosResultados,

                            guardandoEvaluacion = false,

                            preguntaEvaluando = null,

                            errorEvaluacion = null
                        )
                    }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    _estado.update {

                        it.copy(

                            guardandoEvaluacion = false,

                            preguntaEvaluando = null,

                            resumen = null,

                            errorEvaluacion =
                                "La evaluación fue guardada, " +
                                        "pero no se pudieron actualizar " +
                                        "las estadísticas. Actualiza los resultados."
                        )
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.update {

                    it.copy(

                        guardandoEvaluacion = false,

                        preguntaEvaluando = null,

                        errorEvaluacion =
                            obtenerMensajeErrorEvaluacion(e),

                        mensajeEvaluacion = null
                    )
                }

            } finally {

                _estado.update {

                    it.copy(

                        guardandoEvaluacion = false,

                        preguntaEvaluando = null
                    )
                }
            }
        }
    }

    // ==========================================
    // LIMPIAR MENSAJES DE EVALUACIÓN
    // ==========================================

    fun limpiarMensajesEvaluacion() {

        _estado.update {

            it.copy(

                errorEvaluacion = null,

                mensajeEvaluacion = null
            )
        }
    }

    // ==========================================
    // CONTROL DE ERRORES GENERALES
    // ==========================================

    private fun obtenerMensajeError(

        error: Exception

    ): String {

        return when (error) {

            is HttpException -> {

                when (error.code()) {

                    400 ->
                        "La solicitud no es válida."

                    401 ->
                        "Debes iniciar sesión nuevamente."

                    403 ->
                        "No tienes permiso para consultar estos resultados."

                    404 ->
                        "No se encontraron los resultados solicitados."

                    else ->
                        "No fue posible consultar los resultados."
                }
            }

            else ->
                "Error de conexión. Verifica que el servidor esté activo."
        }
    }

    // ==========================================
    // CONTROL DE ERRORES DE EVALUACIÓN
    // ==========================================

    private fun obtenerMensajeErrorEvaluacion(

        error: Exception

    ): String {

        return when (error) {

            is HttpException -> {

                when (error.code()) {

                    400 ->
                        "El puntaje o la evaluación no son válidos."

                    401 ->
                        "Debes iniciar sesión nuevamente."

                    403 ->
                        "No tienes permiso para evaluar esta respuesta."

                    404 ->
                        "No se encontró la respuesta del estudiante."

                    409 ->
                        "Existe un conflicto con la evaluación. " +
                                "Actualiza los resultados."

                    else ->
                        "No fue posible guardar la evaluación."
                }
            }

            else ->
                "Error de conexión. Consulta el resultado antes " +
                        "de volver a guardar la evaluación."
        }
    }
}