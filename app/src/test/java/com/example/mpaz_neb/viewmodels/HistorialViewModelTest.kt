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
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModelTest : StringSpec({

    val actividad1 = Actividad(
        id = 10L,
        nombre = "Sumas básicas",
        modulo = "MATEMATICA",
        curso = 1,
        seccion = "A",
        estado = "DISPONIBLE"
    )

    val actividad2 = Actividad(
        id = 11L,
        nombre = "Restas básicas",
        modulo = "MATEMATICA",
        curso = 1,
        seccion = "A",
        estado = "DISPONIBLE"
    )

    val actividad3 = Actividad(
        id = 12L,
        nombre = "Las vocales",
        modulo = "LECTURA",
        curso = 1,
        seccion = "A",
        estado = "CERRADA"
    )

    val resultado1 = ResultadoResponse(
        id = 1L,
        actividadId = 10L,
        actividadNombre = "Sumas básicas",
        usuarioId = 5L,
        estudiante = "estudiante",
        fecha = "2026-12-12",
        puntajeObtenido = 4,
        puntajeMaximo = 5,
        estado = "EVALUADA"
    )

    val resultado2 = ResultadoResponse(
        id = 2L,
        actividadId = 12L,
        actividadNombre = "Las vocales",
        usuarioId = 5L,
        estudiante = "estudiante",
        fecha = "2026-12-12",
        puntajeObtenido = 3,
        puntajeMaximo = 5,
        estado = "PENDIENTE"
    )

    val respuesta = RespuestaDetalle(
        preguntaId = 20L,
        enunciado = "¿Cuánto es 2 + 3?",
        tipo = "ALTERNATIVA",
        respuesta = "5",
        respuestaCorrecta = "5",
        correcta = true,
        puntajeObtenido = 1,
        puntajeMaximo = 1,
        retroalimentacion = "Muy bien",
        revisada = true
    )

    val detalle = ResultadoDetalle(
        resultado = resultado1,
        respuestas = listOf(respuesta)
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
            api.getActividadesAsignadas(5L, "MATEMATICA")
        } returns listOf(actividad1, actividad2)

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } returns emptyList()

        coEvery {
            api.getHistorialEstudiante(5L)
        } returns listOf(resultado1, resultado2)

        coEvery {
            api.getActividad(10L)
        } returns actividad1

        coEvery {
            api.getActividad(12L)
        } returns actividad3

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } returns detalle
    }

    afterTest {

        unmockkObject(MpazNebInstance)

        Dispatchers.resetMain()
    }

    // ==========================================
    // 1. ESTADO INICIAL
    // ==========================================

    "estado inicial correcto" {

        val vm = HistorialViewModel()

        vm.estado.value.cargando shouldBe true
        vm.estado.value.error shouldBe null
        vm.estado.value.disponibles.isEmpty() shouldBe true
        vm.estado.value.realizadas.isEmpty() shouldBe true
        vm.estado.value.detalle shouldBe null
        vm.estado.value.cargandoDetalle shouldBe false
        vm.estado.value.errorDetalle shouldBe null
    }

    // ==========================================
    // 2. CARGA EXITOSA
    // ==========================================

    "cargar historial correctamente" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null

            vm.estado.value.disponibles shouldBe
                    listOf(actividad2)

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)

            coVerify(exactly = 1) {
                api.getActividadesAsignadas(
                    5L, "MATEMATICA"
                )
            }

            coVerify(exactly = 1) {
                api.getHistorialEstudiante(5L)
            }
        }
    }

    // ==========================================
    // 3. EXCLUIR ACTIVIDADES ENTREGADAS
    // ==========================================

    "actividades entregadas no aparecen disponibles" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.disponibles.any {
                it.id == 10L
            } shouldBe false

            vm.estado.value.disponibles.any {
                it.id == 11L
            } shouldBe true
        }
    }

    // ==========================================
    // 4. FILTRAR MATEMATICA
    // ==========================================

    "historial de matematica excluye lectura" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)

            vm.estado.value.realizadas.contains(
                resultado2
            ) shouldBe false
        }
    }

    // ==========================================
    // 5. FILTRAR LECTURA
    // ==========================================

    "historial de lectura excluye matematica" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "LECTURA")

            advanceUntilIdle()

            vm.estado.value.realizadas shouldBe
                    listOf(resultado2)

            vm.estado.value.disponibles.isEmpty() shouldBe true

            vm.estado.value.error shouldBe null
        }
    }

    // ==========================================
    // 6. ACTIVIDADES CERRADAS
    // ==========================================

    "actividad cerrada permanece en historial" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "LECTURA")

            advanceUntilIdle()

            vm.estado.value.realizadas.first()
                .actividadId shouldBe 12L

            vm.estado.value.realizadas.first()
                .estado shouldBe "PENDIENTE"

            vm.estado.value.disponibles.isEmpty() shouldBe true
        }
    }

    // ==========================================
    // 7. ESTUDIANTE SIN ENTREGAS
    // ==========================================

    "estudiante sin entregas conserva actividades disponibles" {

        coEvery {
            api.getHistorialEstudiante(5L)
        } returns emptyList()

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.disponibles shouldBe
                    listOf(actividad1, actividad2)

            vm.estado.value.realizadas.isEmpty() shouldBe true

            vm.estado.value.cargando shouldBe false

            coVerify(exactly = 0) {
                api.getActividad(any())
            }
        }
    }

    // ==========================================
    // 8. ESTUDIANTE SIN ACTIVIDADES
    // ==========================================

    "estudiante sin actividades ni historial" {

        coEvery {
            api.getActividadesAsignadas(
                5L, "MATEMATICA"
            )
        } returns emptyList()

        coEvery {
            api.getHistorialEstudiante(5L)
        } returns emptyList()

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.disponibles.isEmpty() shouldBe true
            vm.estado.value.realizadas.isEmpty() shouldBe true
            vm.estado.value.error shouldBe null
            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 9. TODAS LAS ACTIVIDADES ENTREGADAS
    // ==========================================

    "todas las actividades asignadas fueron entregadas" {

        coEvery {
            api.getActividadesAsignadas(
                5L, "MATEMATICA"
            )
        } returns listOf(actividad1)

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.disponibles.isEmpty() shouldBe true

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)
        }
    }

    // ==========================================
    // 10. ERROR DE ACTIVIDADES ASIGNADAS
    // ==========================================

    "error al consultar actividades asignadas" {

        coEvery {
            api.getActividadesAsignadas(
                5L, "MATEMATICA"
            )
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "No se pudieron cargar las actividades."

            vm.estado.value.cargando shouldBe false

            coVerify(exactly = 0) {
                api.getHistorialEstudiante(any())
            }
        }
    }

    // ==========================================
    // 11. ERROR DE HISTORIAL
    // ==========================================

    "error al consultar historial del estudiante" {

        coEvery {
            api.getHistorialEstudiante(5L)
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "No se pudieron cargar las actividades."

            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 12. ERROR AL CONSULTAR MODULO
    // ==========================================

    "error al consultar actividad realizada" {

        coEvery {
            api.getActividad(10L)
        } throws RuntimeException(
            "Actividad no encontrada"
        )

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "No se pudieron cargar las actividades."

            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 13. REINTENTAR CARGA
    // ==========================================

    "reintentar carga despues de un error" {

        coEvery {
            api.getHistorialEstudiante(5L)
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            (vm.estado.value.error != null) shouldBe true

            coEvery {
                api.getHistorialEstudiante(5L)
            } returns listOf(resultado1)

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.error shouldBe null

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)

            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 14. CAMBIAR MODULO
    // ==========================================

    "cambiar modulo actualiza el historial" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)

            vm.cargar(5L, "LECTURA")

            advanceUntilIdle()

            vm.estado.value.realizadas shouldBe
                    listOf(resultado2)

            vm.estado.value.disponibles.isEmpty() shouldBe true
        }
    }

    // ==========================================
    // 15. CANCELAR CARGA ANTERIOR
    // ==========================================

    "nueva carga cancela consulta anterior" {

        coEvery {
            api.getActividadesAsignadas(
                5L, "MATEMATICA"
            )
        } coAnswers {

            delay(1000)

            listOf(actividad1, actividad2)
        }

        val vm = HistorialViewModel()

        runTest {

            vm.cargar(5L, "MATEMATICA")

            runCurrent()

            vm.estado.value.cargando shouldBe true

            vm.cargar(5L, "LECTURA")

            advanceUntilIdle()

            vm.estado.value.realizadas shouldBe
                    listOf(resultado2)

            vm.estado.value.error shouldBe null
            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 16. CONSULTAR DETALLE
    // ==========================================

    "cargar detalle de resultado correctamente" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe detalle
            vm.estado.value.cargandoDetalle shouldBe false
            vm.estado.value.errorDetalle shouldBe null

            coVerify(exactly = 1) {
                api.getDetalleResultado(1L, 5L)
            }
        }
    }

    // ==========================================
    // 17. VERIFICAR PUNTAJE
    // ==========================================

    "detalle muestra puntaje del estudiante" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle?.resultado
                ?.puntajeObtenido shouldBe 4

            vm.estado.value.detalle?.resultado
                ?.puntajeMaximo shouldBe 5

            vm.estado.value.detalle?.resultado
                ?.estado shouldBe "EVALUADA"
        }
    }

    // ==========================================
    // 18. VERIFICAR RETROALIMENTACION
    // ==========================================

    "detalle conserva retroalimentacion docente" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            val respuestaObtenida =
                vm.estado.value.detalle?.respuestas?.first()

            respuestaObtenida?.retroalimentacion shouldBe
                    "Muy bien"

            respuestaObtenida?.correcta shouldBe true
            respuestaObtenida?.revisada shouldBe true
            respuestaObtenida?.puntajeObtenido shouldBe 1
        }
    }

    // ==========================================
    // 19. ERROR AL CARGAR DETALLE
    // ==========================================

    "error al consultar detalle de resultado" {

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe null

            vm.estado.value.errorDetalle shouldBe
                    "No se pudo cargar el resultado."

            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 20. REINTENTAR DETALLE
    // ==========================================

    "reintentar detalle despues de un error" {

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            coEvery {
                api.getDetalleResultado(1L, 5L)
            } returns detalle

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe detalle
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 21. CERRAR DETALLE
    // ==========================================

    "cerrar detalle limpia resultado seleccionado" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.cerrarDetalle()

            vm.estado.value.detalle shouldBe null
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 22. CERRAR DETALLE CON ERROR
    // ==========================================

    "cerrar detalle elimina mensaje de error" {

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } throws RuntimeException("Sin conexión")

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            (vm.estado.value.errorDetalle != null) shouldBe true

            vm.cerrarDetalle()

            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.detalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 23. CANCELAR DETALLE EN CARGA
    // ==========================================

    "cerrar detalle cancela consulta pendiente" {

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } coAnswers {

            delay(1000)

            detalle
        }

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            runCurrent()

            vm.estado.value.cargandoDetalle shouldBe true

            vm.cerrarDetalle()

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe null
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 24. CAMBIAR RESULTADO SELECCIONADO
    // ==========================================

    "seleccionar otro resultado cancela detalle anterior" {

        val segundoDetalle = ResultadoDetalle(
            resultado = resultado2,
            respuestas = emptyList()
        )

        coEvery {
            api.getDetalleResultado(1L, 5L)
        } coAnswers {

            delay(1000)

            detalle
        }

        coEvery {
            api.getDetalleResultado(2L, 5L)
        } returns segundoDetalle

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            runCurrent()

            vm.cargarDetalle(2L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe segundoDetalle
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false
        }
    }

    // ==========================================
    // 25. RECARGAR HISTORIAL CIERRA DETALLE
    // ==========================================

    "recargar historial elimina detalle anterior" {

        val vm = HistorialViewModel()

        runTest {

            vm.cargarDetalle(1L, 5L)

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe detalle

            vm.cargar(5L, "MATEMATICA")

            advanceUntilIdle()

            vm.estado.value.detalle shouldBe null
            vm.estado.value.errorDetalle shouldBe null
            vm.estado.value.cargandoDetalle shouldBe false

            vm.estado.value.realizadas shouldBe
                    listOf(resultado1)
        }
    }
})