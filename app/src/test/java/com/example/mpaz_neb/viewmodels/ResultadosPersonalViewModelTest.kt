package com.example.mpaz_neb.viewmodels

import com.example.mpaz_neb.data.model.*
import com.example.mpaz_neb.repository.ResultadoRepository

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class ResultadosPersonalViewModelTest : StringSpec({

    val resultado = ResultadoResponse(
        id = 1L,
        actividadId = 10L,
        actividadNombre = "Sumas básicas",
        usuarioId = 5L,
        estudiante = "estudiante",
        fecha = "2026-12-12",
        puntajeObtenido = 1,
        puntajeMaximo = 2,
        estado = "PENDIENTE"
    )

    val resumen = ResumenActividad(
        actividadId = 10L,
        actividadNombre = "Sumas básicas",
        estadoActividad = "DISPONIBLE",
        totalEntregas = 1,
        evaluadas = 0,
        pendientes = 1,
        promedioPorcentaje = null
    )

    val respuesta = RespuestaDetalle(
        preguntaId = 20L,
        enunciado = "Explica cómo sumar 2 + 3",
        tipo = "DESARROLLO",
        respuesta = "El resultado es 5",
        respuestaCorrecta = "Sumar ambos números",
        correcta = null,
        puntajeObtenido = null,
        puntajeMaximo = 1,
        retroalimentacion = null,
        revisada = false
    )

    val alternativa = respuesta.copy(
        preguntaId = 21L,
        tipo = "ALTERNATIVA",
        correcta = true,
        puntajeObtenido = 1,
        revisada = true
    )

    val detalle = ResultadoDetalle(
        resultado = resultado,
        respuestas = listOf(respuesta, alternativa)
    )

    val evaluacion = EvaluacionResponse(
        resultadoId = 1L,
        preguntaId = 20L,
        puntajePregunta = 1,
        puntajeObtenido = 2,
        puntajeMaximo = 2,
        estado = "EVALUADA",
        correcta = true,
        revisada = true,
        retroalimentacion = "Muy bien",
        mensaje = "Evaluación guardada"
    )

    fun crearRepositorio(): ResultadoRepository {

        val repository = mockk<ResultadoRepository>()

        coEvery {
            repository.obtenerResumen(10L, 2L)
        } returns resumen

        coEvery {
            repository.obtenerResultados(10L, 2L)
        } returns listOf(resultado)

        coEvery {
            repository.obtenerDetalle(1L, 2L)
        } returns detalle

        return repository
    }

    fun errorHttp(codigo: Int): HttpException {

        return HttpException(
            Response.error<Any>(
                codigo,
                "".toResponseBody()
            )
        )
    }

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // ==========================================
    // ESTADO INICIAL
    // ==========================================

    "estado inicial correcto" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.estado.value.cargando shouldBe true
        vm.estado.value.error shouldBe null
        vm.estado.value.resultados.isEmpty() shouldBe true
        vm.estado.value.filtro shouldBe "TODOS"
        vm.estado.value.detalle shouldBe null
        vm.estado.value.guardandoEvaluacion shouldBe false
    }

    // ==========================================
    // CARGA DE RESULTADOS
    // ==========================================

    "cargar resultados correctamente" {

        val repository = crearRepositorio()
        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarResultados(10L, 2L)
            advanceUntilIdle()

            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null
            vm.estado.value.resumen shouldBe resumen
            vm.estado.value.resultados shouldBe
                    listOf(resultado)

            coVerify(exactly = 1) {
                repository.obtenerResumen(10L, 2L)
            }

            coVerify(exactly = 1) {
                repository.obtenerResultados(10L, 2L)
            }
        }
    }

    "cargar actividad sin entregas" {

        val repository = crearRepositorio()

        coEvery {
            repository.obtenerResultados(10L, 2L)
        } returns emptyList()

        coEvery {
            repository.obtenerResumen(10L, 2L)
        } returns resumen.copy(
            totalEntregas = 0,
            pendientes = 0
        )

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarResultados(10L, 2L)
            advanceUntilIdle()

            vm.estado.value.resultados.isEmpty() shouldBe true
            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null
            vm.estado.value.resumen?.totalEntregas shouldBe 0
        }
    }

    "error de conexion al cargar resultados" {

        val repository = crearRepositorio()

        coEvery {
            repository.obtenerResumen(10L, 2L)
        } throws RuntimeException("Sin conexión")

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarResultados(10L, 2L)
            advanceUntilIdle()

            vm.estado.value.cargando shouldBe false

            vm.estado.value.error shouldBe
                    "Error de conexión. Verifica que el servidor esté activo."
        }
    }

    // ==========================================
    // ERRORES HTTP DE CONSULTA
    // ==========================================

    val erroresConsulta = mapOf(
        400 to "La solicitud no es válida.",
        401 to "Debes iniciar sesión nuevamente.",
        403 to "No tienes permiso para consultar estos resultados.",
        404 to "No se encontraron los resultados solicitados.",
        500 to "No fue posible consultar los resultados."
    )

    erroresConsulta.forEach { (codigo, mensaje) ->

        "consulta con error HTTP $codigo" {

            val repository = crearRepositorio()

            coEvery {
                repository.obtenerResumen(10L, 2L)
            } throws errorHttp(codigo)

            val vm = ResultadosPersonalViewModel(repository)

            runTest {

                vm.cargarResultados(10L, 2L)
                advanceUntilIdle()

                vm.estado.value.error shouldBe mensaje
                vm.estado.value.cargando shouldBe false
            }
        }
    }

    // ==========================================
    // FILTROS
    // ==========================================

    "cambiar filtro a evaluadas" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.cambiarFiltro("EVALUADA")

        vm.estado.value.filtro shouldBe "EVALUADA"
    }

    "cambiar filtro a pendientes" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.cambiarFiltro("PENDIENTE")

        vm.estado.value.filtro shouldBe "PENDIENTE"
    }

    "cambiar filtro a todos" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.cambiarFiltro("PENDIENTE")
        vm.cambiarFiltro("TODOS")

        vm.estado.value.filtro shouldBe "TODOS"
    }

    // ==========================================
    // DETALLE DE RESULTADOS
    // ==========================================

    "cargar detalle correctamente" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.estado.value.detalle shouldBe detalle
            vm.estado.value.cargandoDetalle shouldBe false
            vm.estado.value.errorDetalle shouldBe null
        }
    }

    "error al cargar detalle" {

        val repository = crearRepositorio()

        coEvery {
            repository.obtenerDetalle(1L, 2L)
        } throws errorHttp(404)

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.estado.value.detalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false

            vm.estado.value.errorDetalle shouldBe
                    "No se encontraron los resultados solicitados."
        }
    }

    "cerrar detalle elimina resultado seleccionado" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.cerrarDetalle()

            vm.estado.value.detalle shouldBe null
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // VALIDACIONES DE EVALUACIÓN
    // ==========================================

    "asistente no puede evaluar respuestas" {

        val repository = crearRepositorio()
        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "ASISTENTE", 1, "Bien"
            )

            advanceUntilIdle()

            (vm.estado.value.errorEvaluacion != null) shouldBe true

            coVerify(exactly = 0) {
                repository.evaluarRespuesta(
                    any(), any(), any(), any(), any()
                )
            }
        }
    }

    "docente no puede evaluar sin detalle cargado" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.evaluarRespuesta(
            1L, 20L, 2L,
            "DOCENTE", 1, "Bien"
        )

        (vm.estado.value.errorEvaluacion != null) shouldBe true
    }

    "evaluar resultado diferente al seleccionado" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                99L, 20L, 2L,
                "DOCENTE", 1, "Bien"
            )

            (vm.estado.value.errorEvaluacion != null) shouldBe true
        }
    }

    "evaluar pregunta inexistente" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 99L, 2L,
                "DOCENTE", 1, "Bien"
            )

            vm.estado.value.errorEvaluacion shouldBe
                    "No se encontró la respuesta seleccionada."
        }
    }

    "no permite evaluar preguntas de alternativa" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 21L, 2L,
                "DOCENTE", 1, "Bien"
            )

            vm.estado.value.errorEvaluacion shouldBe
                    "Solo se pueden evaluar preguntas de desarrollo."
        }
    }

    "no permite puntaje superior al maximo" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", 5, "Bien"
            )

            vm.estado.value.errorEvaluacion shouldBe
                    "El puntaje debe estar entre 0 y 1."
        }
    }

    "no permite puntaje negativo" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", -1, "Bien"
            )

            vm.estado.value.errorEvaluacion shouldBe
                    "El puntaje debe estar entre 0 y 1."
        }
    }

    "no permite retroalimentacion demasiado extensa" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", 1, "a".repeat(1001)
            )

            vm.estado.value.errorEvaluacion shouldBe
                    "La retroalimentación no puede superar los 1000 caracteres."
        }
    }

    // ==========================================
    // EVALUACIÓN EXITOSA
    // ==========================================

    "docente evalua respuesta correctamente" {

        val repository = crearRepositorio()

        val resultadoActualizado = resultado.copy(
            puntajeObtenido = 2,
            estado = "EVALUADA"
        )

        val detalleActualizado = ResultadoDetalle(
            resultado = resultadoActualizado,
            respuestas = listOf(
                respuesta.copy(
                    correcta = true,
                    puntajeObtenido = 1,
                    revisada = true,
                    retroalimentacion = "Muy bien"
                ),
                alternativa
            )
        )

        coEvery {
            repository.evaluarRespuesta(
                1L, 20L, 2L, 1, "Muy bien"
            )
        } returns evaluacion

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarResultados(10L, 2L)
            advanceUntilIdle()

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            coEvery {
                repository.obtenerDetalle(1L, 2L)
            } returns detalleActualizado

            coEvery {
                repository.obtenerResultados(10L, 2L)
            } returns listOf(resultadoActualizado)

            coEvery {
                repository.obtenerResumen(10L, 2L)
            } returns resumen.copy(
                evaluadas = 1,
                pendientes = 0,
                promedioPorcentaje = 100.0
            )

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", 1, "  Muy bien  "
            )

            advanceUntilIdle()

            vm.estado.value.guardandoEvaluacion shouldBe false
            vm.estado.value.preguntaEvaluando shouldBe null
            vm.estado.value.errorEvaluacion shouldBe null

            vm.estado.value.mensajeEvaluacion shouldBe
                    "Evaluación guardada"

            vm.estado.value.detalle?.resultado?.estado shouldBe
                    "EVALUADA"

            vm.estado.value.detalle?.resultado?.puntajeObtenido shouldBe 2

            vm.estado.value.resumen?.evaluadas shouldBe 1

            vm.estado.value.resultados.first().estado shouldBe
                    "EVALUADA"

            coVerify(exactly = 1) {
                repository.evaluarRespuesta(
                    1L, 20L, 2L, 1, "Muy bien"
                )
            }
        }
    }

    // ==========================================
    // ERROR AL ACTUALIZAR ESTADÍSTICAS
    // ==========================================

    "evaluacion guardada pero falla recarga de datos" {

        val repository = crearRepositorio()

        coEvery {
            repository.evaluarRespuesta(
                1L, 20L, 2L, 1, "Muy bien"
            )
        } returns evaluacion

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarResultados(10L, 2L)
            advanceUntilIdle()

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            coEvery {
                repository.obtenerDetalle(1L, 2L)
            } throws RuntimeException("Sin conexión")

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", 1, "Muy bien"
            )

            advanceUntilIdle()

            vm.estado.value.guardandoEvaluacion shouldBe false
            vm.estado.value.resumen shouldBe null

            vm.estado.value.detalle?.resultado?.estado shouldBe
                    "EVALUADA"

            vm.estado.value.detalle?.resultado?.puntajeObtenido shouldBe 2

            vm.estado.value.errorEvaluacion shouldBe
                    "La evaluación fue guardada, pero no se pudieron actualizar las estadísticas. Actualiza los resultados."
        }
    }

    // ==========================================
    // ERRORES HTTP DE EVALUACIÓN
    // ==========================================

    val erroresEvaluacion = mapOf(
        400 to "El puntaje o la evaluación no son válidos.",
        401 to "Debes iniciar sesión nuevamente.",
        403 to "No tienes permiso para evaluar esta respuesta.",
        404 to "No se encontró la respuesta del estudiante.",
        409 to "Existe un conflicto con la evaluación. Actualiza los resultados.",
        500 to "No fue posible guardar la evaluación."
    )

    erroresEvaluacion.forEach { (codigo, mensaje) ->

        "evaluacion con error HTTP $codigo" {

            val repository = crearRepositorio()

            coEvery {
                repository.evaluarRespuesta(
                    any(), any(), any(), any(), any()
                )
            } throws errorHttp(codigo)

            val vm = ResultadosPersonalViewModel(repository)

            runTest {

                vm.cargarDetalle(1L, 2L)
                advanceUntilIdle()

                vm.evaluarRespuesta(
                    1L, 20L, 2L,
                    "DOCENTE", 1, "Bien"
                )

                advanceUntilIdle()

                vm.estado.value.errorEvaluacion shouldBe mensaje
                vm.estado.value.guardandoEvaluacion shouldBe false
                vm.estado.value.preguntaEvaluando shouldBe null
                vm.estado.value.mensajeEvaluacion shouldBe null
            }
        }
    }

    // ==========================================
    // ERROR DE CONEXIÓN AL EVALUAR
    // ==========================================

    "error de conexion al guardar evaluacion" {

        val repository = crearRepositorio()

        coEvery {
            repository.evaluarRespuesta(
                any(), any(), any(), any(), any()
            )
        } throws RuntimeException("Sin conexión")

        val vm = ResultadosPersonalViewModel(repository)

        runTest {

            vm.cargarDetalle(1L, 2L)
            advanceUntilIdle()

            vm.evaluarRespuesta(
                1L, 20L, 2L,
                "DOCENTE", 1, "Bien"
            )

            advanceUntilIdle()

            vm.estado.value.guardandoEvaluacion shouldBe false

            vm.estado.value.errorEvaluacion shouldBe
                    "Error de conexión. Consulta el resultado antes de volver a guardar la evaluación."
        }
    }

    // ==========================================
    // LIMPIAR MENSAJES
    // ==========================================

    "limpiar mensajes de evaluacion" {

        val vm = ResultadosPersonalViewModel(
            crearRepositorio()
        )

        vm.evaluarRespuesta(
            1L, 20L, 2L,
            "ASISTENTE", 1, "Bien"
        )

        vm.limpiarMensajesEvaluacion()

        vm.estado.value.errorEvaluacion shouldBe null
        vm.estado.value.mensajeEvaluacion shouldBe null
    }
})