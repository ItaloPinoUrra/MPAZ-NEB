package com.example.mpaz_neb.viewmodels

import com.example.mpaz_neb.data.model.*
import com.example.mpaz_neb.data.remote.MpazNebApi
import com.example.mpaz_neb.data.remote.MpazNebInstance

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject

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
class ResolverActividadViewModelTest : StringSpec({

    val actividad = Actividad(
        id = 10L,
        nombre = "Sumas básicas",
        modulo = "MATEMATICA",
        curso = 1,
        seccion = "A",
        estado = "DISPONIBLE"
    )

    val pregunta1 = PreguntaEstudiante(
        id = 1L,
        enunciado = "¿Cuánto es 2 + 3?",
        tipo = "ALTERNATIVA",
        alternativas = "4|5|6",
        orden = 1
    )

    val pregunta2 = PreguntaEstudiante(
        id = 2L,
        enunciado = "Explica cómo sumar 3 + 4",
        tipo = "DESARROLLO",
        alternativas = null,
        orden = 2
    )

    val preguntas = listOf(pregunta1, pregunta2)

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

    lateinit var api: MpazNebApi

    beforeTest {

        Dispatchers.setMain(StandardTestDispatcher())

        api = mockk<MpazNebApi>()

        mockkObject(MpazNebInstance)

        every {
            MpazNebInstance.api
        } returns api

        coEvery {
            api.getPreguntasEstudiante(10L, 5L)
        } returns preguntas

        coEvery {
            api.getActividad(10L)
        } returns actividad

        coEvery {
            api.entregarActividad(any())
        } returns resultado
    }

    afterTest {

        unmockkObject(MpazNebInstance)

        Dispatchers.resetMain()
    }

    // ==========================================
    // ESTADO INICIAL
    // ==========================================

    "estado inicial correcto" {

        val vm = ResolverActividadViewModel()

        vm.estado.value.cargando shouldBe true
        vm.estado.value.error shouldBe null
        vm.estado.value.actividad shouldBe null
        vm.estado.value.preguntas.isEmpty() shouldBe true
        vm.estado.value.respuestas.isEmpty() shouldBe true
        vm.estado.value.enviando shouldBe false
        vm.estado.value.resultado shouldBe null
    }

    // ==========================================
    // CARGA DE ACTIVIDADES
    // ==========================================

    "cargar actividad correctamente" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)

            advanceUntilIdle()

            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null
            vm.estado.value.actividad shouldBe actividad
            vm.estado.value.preguntas shouldBe preguntas

            coVerify(exactly = 1) {
                api.getPreguntasEstudiante(10L, 5L)
            }

            coVerify(exactly = 1) {
                api.getActividad(10L)
            }
        }
    }

    "evitar cargar dos veces la misma actividad" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                api.getPreguntasEstudiante(10L, 5L)
            }
        }
    }

    "error al cargar actividad" {

        coEvery {
            api.getPreguntasEstudiante(10L, 5L)
        } throws RuntimeException("Sin conexión")

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)

            advanceUntilIdle()

            vm.estado.value.cargando shouldBe false
            vm.estado.value.actividad shouldBe null

            vm.estado.value.error shouldBe
                    "No se pudo cargar la actividad. Comprueba que siga disponible."
        }
    }

    "permite reintentar carga despues de un error" {

        coEvery {
            api.getPreguntasEstudiante(10L, 5L)
        } throws RuntimeException("Sin conexión")

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            coEvery {
                api.getPreguntasEstudiante(10L, 5L)
            } returns preguntas

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.error shouldBe null
            vm.estado.value.actividad shouldBe actividad
            vm.estado.value.preguntas shouldBe preguntas
        }
    }

    // ==========================================
    // RESPONDER PREGUNTAS
    // ==========================================

    "guardar respuesta de estudiante" {

        val vm = ResolverActividadViewModel()

        vm.responder(1L, "5")

        vm.estado.value.respuestas[1L] shouldBe "5"
    }

    "modificar respuesta anterior" {

        val vm = ResolverActividadViewModel()

        vm.responder(1L, "4")
        vm.responder(1L, "5")

        vm.estado.value.respuestas[1L] shouldBe "5"
        vm.estado.value.respuestas.size shouldBe 1
    }

    "guardar varias respuestas" {

        val vm = ResolverActividadViewModel()

        vm.responder(1L, "5")
        vm.responder(2L, "Sumar ambos números")

        vm.estado.value.respuestas.size shouldBe 2

        vm.estado.value.respuestas[1L] shouldBe "5"

        vm.estado.value.respuestas[2L] shouldBe
                "Sumar ambos números"
    }

    // ==========================================
    // VALIDACIONES DE ENTREGA
    // ==========================================

    "no permite entregar mientras carga" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            coVerify(exactly = 0) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite entregar actividad diferente" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(99L, 5L)
            advanceUntilIdle()

            coVerify(exactly = 0) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite entregar con usuario diferente" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 99L)
            advanceUntilIdle()

            coVerify(exactly = 0) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite entregar actividad sin preguntas" {

        coEvery {
            api.getPreguntasEstudiante(10L, 5L)
        } returns emptyList()

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.errorEntrega shouldBe
                    "La actividad no tiene preguntas."

            coVerify(exactly = 0) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite entregar preguntas incompletas" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.errorEntrega shouldBe
                    "Debes responder todas las preguntas."

            coVerify(exactly = 0) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite entregar respuestas en blanco" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "   ")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.errorEntrega shouldBe
                    "Debes responder todas las preguntas."
        }
    }

    "responder elimina mensaje de error anterior" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.finalizarActividad(10L, 5L)

            vm.estado.value.errorEntrega shouldBe
                    "Debes responder todas las preguntas."

            vm.responder(1L, "5")

            vm.estado.value.errorEntrega shouldBe null
        }
    }

    // ==========================================
    // ENTREGA EXITOSA
    // ==========================================

    "entregar actividad correctamente" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "  5  ")
            vm.responder(2L, "  Sumar ambos números  ")

            vm.finalizarActividad(10L, 5L)

            vm.estado.value.enviando shouldBe true

            advanceUntilIdle()

            vm.estado.value.enviando shouldBe false
            vm.estado.value.errorEntrega shouldBe null
            vm.estado.value.resultado shouldBe resultado

            coVerify(exactly = 1) {

                api.entregarActividad(
                    EntregaRequest(
                        usuarioId = 5L,
                        actividadId = 10L,
                        respuestas = listOf(
                            RespuestaRequest(1L, "5"),
                            RespuestaRequest(
                                2L,
                                "Sumar ambos números"
                            )
                        )
                    )
                )
            }
        }
    }

    "no permite responder mientras envia actividad" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)

            vm.responder(1L, "6")

            vm.estado.value.respuestas[1L] shouldBe "5"

            advanceUntilIdle()
        }
    }

    "no permite enviar dos veces simultaneamente" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)
            vm.finalizarActividad(10L, 5L)

            advanceUntilIdle()

            coVerify(exactly = 1) {
                api.entregarActividad(any())
            }
        }
    }

    "no permite modificar respuestas despues de entregar" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "6")

            vm.estado.value.respuestas[1L] shouldBe "5"
        }
    }

    "no permite volver a entregar actividad finalizada" {

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                api.entregarActividad(any())
            }
        }
    }

    // ==========================================
    // ERRORES HTTP
    // ==========================================

    val errores = mapOf(

        400 to
                "Revisa que todas las respuestas sean válidas.",

        403 to
                "La actividad ya no está disponible o no tienes acceso.",

        404 to
                "No se encontró la actividad o el estudiante.",

        409 to
                "La actividad ya fue entregada o presenta un problema de configuración.",

        500 to
                "No se pudo guardar la actividad."
    )

    errores.forEach { (codigo, mensaje) ->

        "entrega con error HTTP $codigo" {

            coEvery {
                api.entregarActividad(any())
            } throws HttpException(
                Response.error<Any>(
                    codigo,
                    "".toResponseBody()
                )
            )

            val vm = ResolverActividadViewModel()

            runTest {

                vm.cargar(10L, 5L)
                advanceUntilIdle()

                vm.responder(1L, "5")
                vm.responder(2L, "Sumar ambos números")

                vm.finalizarActividad(10L, 5L)
                advanceUntilIdle()

                vm.estado.value.enviando shouldBe false
                vm.estado.value.resultado shouldBe null
                vm.estado.value.errorEntrega shouldBe mensaje

                vm.estado.value.respuestas.size shouldBe 2
            }
        }
    }

    // ==========================================
    // ERROR DE CONEXIÓN
    // ==========================================

    "error de conexion al entregar actividad" {

        coEvery {
            api.entregarActividad(any())
        } throws RuntimeException("Sin conexión")

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.enviando shouldBe false
            vm.estado.value.resultado shouldBe null

            vm.estado.value.errorEntrega shouldBe
                    "Error de conexión con el servidor. Intenta nuevamente."
        }
    }

    "permite reintentar entrega despues de error" {

        coEvery {
            api.entregarActividad(any())
        } throws RuntimeException("Sin conexión")

        val vm = ResolverActividadViewModel()

        runTest {

            vm.cargar(10L, 5L)
            advanceUntilIdle()

            vm.responder(1L, "5")
            vm.responder(2L, "Sumar ambos números")

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            coEvery {
                api.entregarActividad(any())
            } returns resultado

            vm.finalizarActividad(10L, 5L)
            advanceUntilIdle()

            vm.estado.value.errorEntrega shouldBe null
            vm.estado.value.resultado shouldBe resultado
            vm.estado.value.enviando shouldBe false
        }
    }
})