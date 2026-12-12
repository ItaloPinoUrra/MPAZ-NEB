package com.example.mpaz_neb.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpaz_neb.data.model.*
import com.example.mpaz_neb.data.remote.MpazNebInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ResolverEstado(
    val cargando: Boolean = true,
    val error: String? = null,
    val actividad: Actividad? = null,
    val preguntas: List<PreguntaEstudiante> = emptyList(),
    val respuestas: Map<Long, String> = emptyMap(),
    val enviando: Boolean = false,
    val errorEntrega: String? = null,
    val resultado: ResultadoResponse? = null
)

class ResolverActividadViewModel : ViewModel() {

    private val _estado =
        MutableStateFlow(ResolverEstado())

    val estado = _estado.asStateFlow()

    private var solicitud: Pair<Long, Long>? = null

    // ===== CARGAR ACTIVIDAD =====

    fun cargar(id: Long, usuarioId: Long) {

        if (solicitud == (id to usuarioId)) return

        solicitud = id to usuarioId

        viewModelScope.launch {

            _estado.value = ResolverEstado()

            try {

                val preguntas =
                    MpazNebInstance.api.getPreguntasEstudiante(
                        id,
                        usuarioId
                    )

                val actividad =
                    MpazNebInstance.api.getActividad(id)

                _estado.value = ResolverEstado(
                    cargando = false,
                    actividad = actividad,
                    preguntas = preguntas
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                solicitud = null

                _estado.value = ResolverEstado(
                    cargando = false,
                    error = "No se pudo cargar la actividad. " +
                            "Comprueba que siga disponible."
                )
            }
        }
    }

    // ===== RESPONDER PREGUNTAS =====

    fun responder(id: Long, respuesta: String) {

        if (_estado.value.enviando ||
            _estado.value.resultado != null
        ) return

        _estado.update {

            it.copy(
                respuestas = it.respuestas + (id to respuesta),
                errorEntrega = null
            )
        }
    }

    // ===== FINALIZAR ACTIVIDAD =====

    fun finalizarActividad(
        actividadId: Long,
        usuarioId: Long
    ) {

        val actual = _estado.value

        if (actual.enviando ||
            actual.resultado != null ||
            actual.cargando
        ) return

        if (actual.actividad?.id != actividadId) return

        if (solicitud != (actividadId to usuarioId)) return

        if (actual.preguntas.isEmpty()) {

            _estado.update {
                it.copy(
                    errorEntrega = "La actividad no tiene preguntas."
                )
            }

            return
        }

        val todasRespondidas =
            actual.preguntas.all { pregunta ->

                !actual.respuestas[pregunta.id]
                    .isNullOrBlank()
            }

        if (!todasRespondidas) {

            _estado.update {
                it.copy(
                    errorEntrega =
                        "Debes responder todas las preguntas."
                )
            }

            return
        }

        val respuestas = actual.preguntas.map { pregunta ->

            RespuestaRequest(
                preguntaId = pregunta.id,
                respuesta = actual.respuestas[pregunta.id]
                    .orEmpty()
                    .trim()
            )
        }

        val request = EntregaRequest(
            usuarioId = usuarioId,
            actividadId = actividadId,
            respuestas = respuestas
        )

        _estado.update {
            it.copy(
                enviando = true,
                errorEntrega = null
            )
        }

        viewModelScope.launch {

            try {

                val resultado =
                    MpazNebInstance.api.entregarActividad(
                        request
                    )

                _estado.update {

                    it.copy(
                        enviando = false,
                        resultado = resultado,
                        errorEntrega = null
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                val mensaje = when (e.code()) {

                    400 ->
                        "Revisa que todas las respuestas sean válidas."

                    403 ->
                        "La actividad ya no está disponible " +
                                "o no tienes acceso."

                    404 ->
                        "No se encontró la actividad o el estudiante."

                    409 ->
                        "La actividad ya fue entregada " +
                                "o presenta un problema de configuración."

                    else ->
                        "No se pudo guardar la actividad."
                }

                _estado.update {

                    it.copy(
                        enviando = false,
                        errorEntrega = mensaje
                    )
                }

            } catch (e: Exception) {

                _estado.update {

                    it.copy(
                        enviando = false,
                        errorEntrega =
                            "Error de conexión con el servidor. " +
                                    "Intenta nuevamente."
                    )
                }
            }
        }
    }
}