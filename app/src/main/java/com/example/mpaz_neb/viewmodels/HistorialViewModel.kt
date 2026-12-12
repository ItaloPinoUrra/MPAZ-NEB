package com.example.mpaz_neb.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpaz_neb.data.model.Actividad
import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.data.model.ResultadoDetalle
import com.example.mpaz_neb.data.remote.MpazNebInstance
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistorialEstado(
    val cargando: Boolean = true,
    val error: String? = null,
    val disponibles: List<Actividad> = emptyList(),
    val realizadas: List<ResultadoResponse> = emptyList(),
    val detalle: ResultadoDetalle? = null,
    val cargandoDetalle: Boolean = false,
    val errorDetalle: String? = null
)

class HistorialViewModel : ViewModel() {

    private val _estado =
        MutableStateFlow(HistorialEstado())

    val estado = _estado.asStateFlow()

    private var trabajoCarga: Job? = null

    private var trabajoDetalle: Job? = null

    // ===== CARGAR ACTIVIDADES E HISTORIAL =====

    fun cargar(
        usuarioId: Long,
        modulo: String
    ) {

        trabajoCarga?.cancel()

        trabajoDetalle?.cancel()

        trabajoCarga = viewModelScope.launch {

            _estado.value = HistorialEstado(
                cargando = true
            )

            try {

                val actividades =
                    MpazNebInstance.api.getActividadesAsignadas(
                        usuarioId,
                        modulo
                    )

                val historial =
                    MpazNebInstance.api.getHistorialEstudiante(
                        usuarioId
                    )

                val idsRealizadas =
                    historial.map {
                        it.actividadId
                    }.toSet()

                // Excluir las actividades ya entregadas

                val disponibles =
                    actividades.filter {

                        it.id !in idsRealizadas
                    }

                // Identificar el módulo de las realizadas

                val realizadas = mutableListOf<ResultadoResponse>()

                for (resultado in historial) {

                    val actividad =
                        MpazNebInstance.api.getActividad(
                            resultado.actividadId
                        )

                    if (actividad.modulo == modulo) {

                        realizadas.add(resultado)
                    }
                }

                _estado.value = HistorialEstado(
                    cargando = false,
                    disponibles = disponibles,
                    realizadas = realizadas
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _estado.update {

                    it.copy(
                        cargando = false,
                        error = "No se pudieron cargar las actividades."
                    )
                }
            }
        }
    }

    // ===== CONSULTAR DETALLE =====

    fun cargarDetalle(
        resultadoId: Long,
        usuarioId: Long
    ) {

        trabajoDetalle?.cancel()

        trabajoDetalle = viewModelScope.launch {

            _estado.update {

                it.copy(
                    cargandoDetalle = true,
                    detalle = null,
                    errorDetalle = null
                )
            }

            try {

                val detalle =
                    MpazNebInstance.api.getDetalleResultado(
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
                        errorDetalle =
                            "No se pudo cargar el resultado."
                    )
                }
            }
        }
    }

    // ===== CERRAR DETALLE =====

    fun cerrarDetalle() {

        trabajoDetalle?.cancel()

        _estado.update {

            it.copy(
                detalle = null,
                cargandoDetalle = false,
                errorDetalle = null
            )
        }
    }
}