package com.example.mpaz_neb.viewmodels

import com.example.mpaz_neb.data.model.Pregunta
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
class PreguntaViewModelTest : StringSpec({

    val pregunta1 = Pregunta(
        id = 1L,
        actividadId = 10L,
        enunciado = "¿Cuánto es 2 + 3?",
        tipo = "ALTERNATIVA",
        alternativas = "4|5|6",
        respuestaCorrecta = "5",
        retroalimentacion = "Muy bien",
        orden = 1
    )

    val pregunta2 = Pregunta(
        id = 2L,
        actividadId = 10L,
        enunciado = "Explica cómo sumar",
        tipo = "DESARROLLO",
        alternativas = null,
        respuestaCorrecta = "Sumar ambos números",
        retroalimentacion = null,
        orden = 2
    )

    val preguntas = listOf(pregunta1, pregunta2)

    lateinit var api: MpazNebApi

    beforeTest {

        Dispatchers.setMain(StandardTestDispatcher())

        api = mockk<MpazNebApi>()

        mockkObject(MpazNebInstance)

        every {
            MpazNebInstance.api
        } returns api

        coEvery {
            api.getPreguntas(10L)
        } returns preguntas

        coEvery {
            api.crearPregunta(10L, any())
        } returns pregunta1

        coEvery {
            api.actualizarPregunta(1L, any())
        } returns pregunta1

        coEvery {
            api.eliminarPregunta(any())
        } returns Unit
    }

    afterTest {

        unmockkObject(MpazNebInstance)

        Dispatchers.resetMain()
    }

    // ==========================================
    // ESTADO INICIAL
    // ==========================================

    "estado inicial correcto" {

        val vm = PreguntaViewModel()

        vm.preguntas.value.isEmpty() shouldBe true
        vm.actividadId.value shouldBe null
        vm.cargando.value shouldBe true
        vm.error.value shouldBe null
        vm.form.value shouldBe FormPreguntaState()
    }

    // ==========================================
    // CARGAR PREGUNTAS
    // ==========================================

    "cargar preguntas correctamente" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)

            advanceUntilIdle()

            vm.preguntas.value shouldBe preguntas
            vm.actividadId.value shouldBe 10L
            vm.cargando.value shouldBe false
            vm.error.value shouldBe null

            coVerify(exactly = 1) {
                api.getPreguntas(10L)
            }
        }
    }

    "cargar actividad sin preguntas" {

        coEvery {
            api.getPreguntas(10L)
        } returns emptyList()

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)

            advanceUntilIdle()

            vm.preguntas.value.isEmpty() shouldBe true
            vm.cargando.value shouldBe false
            vm.error.value shouldBe null
        }
    }

    "error al cargar preguntas" {

        coEvery {
            api.getPreguntas(10L)
        } throws RuntimeException("Sin conexión")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)

            advanceUntilIdle()

            vm.error.value shouldBe "Sin conexión"
            vm.cargando.value shouldBe false
        }
    }

    "error sin mensaje al cargar preguntas" {

        coEvery {
            api.getPreguntas(10L)
        } throws RuntimeException()

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)

            advanceUntilIdle()

            vm.error.value shouldBe
                    "Error al cargar preguntas"

            vm.cargando.value shouldBe false
        }
    }

    "reintentar carga despues de error" {

        coEvery {
            api.getPreguntas(10L)
        } throws RuntimeException("Sin conexión")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.error.value shouldBe "Sin conexión"

            coEvery {
                api.getPreguntas(10L)
            } returns preguntas

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.preguntas.value shouldBe preguntas
            vm.error.value shouldBe null
            vm.cargando.value shouldBe false
        }
    }

    // ==========================================
    // FORMULARIO
    // ==========================================

    "actualizar todos los campos del formulario" {

        val vm = PreguntaViewModel()

        vm.onEnunciadoChange("Nueva pregunta")
        vm.onTipoChange("ALTERNATIVA")
        vm.onAlternativasChange("A|B|C")
        vm.onRespuestaChange("A")
        vm.onRetroChange("Correcto")
        vm.onOrdenChange(3)

        val form = vm.form.value

        form.enunciado shouldBe "Nueva pregunta"
        form.tipo shouldBe "ALTERNATIVA"
        form.alternativas shouldBe "A|B|C"
        form.respuestaCorrecta shouldBe "A"
        form.retroalimentacion shouldBe "Correcto"
        form.orden shouldBe 3
    }

    "resetForm sin preguntas utiliza orden uno" {

        val vm = PreguntaViewModel()

        vm.onEnunciadoChange("Pregunta")
        vm.onRespuestaChange("Respuesta")

        vm.resetForm()

        vm.form.value shouldBe FormPreguntaState()
    }

    "resetForm calcula siguiente orden" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.resetForm()

            vm.form.value.orden shouldBe 3
            vm.form.value.enunciado shouldBe ""
            vm.form.value.editandoId shouldBe null
        }
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    "no permite crear sin actividad seleccionada" {

        val vm = PreguntaViewModel()

        runTest {

            vm.onEnunciadoChange("Pregunta")
            vm.onRespuestaChange("Respuesta")

            vm.crearPregunta()

            advanceUntilIdle()

            coVerify(exactly = 0) {
                api.crearPregunta(any(), any())
            }

            vm.form.value.creada shouldBe false
        }
    }

    "no permite crear sin enunciado" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onRespuestaChange("5")

            vm.crearPregunta()

            vm.form.value.error shouldBe
                    "Enunciado y respuesta correcta son obligatorios"

            coVerify(exactly = 0) {
                api.crearPregunta(any(), any())
            }
        }
    }

    "no permite crear sin respuesta correcta" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("¿Cuánto es 2 + 3?")

            vm.crearPregunta()

            vm.form.value.error shouldBe
                    "Enunciado y respuesta correcta son obligatorios"

            coVerify(exactly = 0) {
                api.crearPregunta(any(), any())
            }
        }
    }

    "no permite enunciado compuesto por espacios" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("   ")
            vm.onRespuestaChange("5")

            vm.crearPregunta()

            vm.form.value.error shouldBe
                    "Enunciado y respuesta correcta son obligatorios"
        }
    }

    "modificar enunciado elimina error anterior" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.crearPregunta()

            (vm.form.value.error != null) shouldBe true

            vm.onEnunciadoChange("Nueva pregunta")

            vm.form.value.error shouldBe null
        }
    }

    // ==========================================
    // CREAR PREGUNTAS
    // ==========================================

    "crear pregunta de alternativa correctamente" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("¿Cuánto es 2 + 3?")
            vm.onTipoChange("ALTERNATIVA")
            vm.onAlternativasChange("4|5|6")
            vm.onRespuestaChange("5")
            vm.onRetroChange("Muy bien")
            vm.onOrdenChange(1)

            vm.crearPregunta()

            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.cargando shouldBe false
            vm.form.value.error shouldBe null

            coVerify(exactly = 1) {

                api.crearPregunta(
                    10L,
                    pregunta1.copy(id = 0L)
                )
            }

            coVerify(exactly = 2) {
                api.getPreguntas(10L)
            }
        }
    }

    "crear pregunta de desarrollo sin alternativas" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Explica cómo sumar")
            vm.onTipoChange("DESARROLLO")
            vm.onAlternativasChange("A|B|C")
            vm.onRespuestaChange("Sumar ambos números")
            vm.onOrdenChange(2)

            vm.crearPregunta()

            advanceUntilIdle()

            vm.form.value.creada shouldBe true

            coVerify(exactly = 1) {

                api.crearPregunta(
                    10L,
                    pregunta2.copy(id = 0L)
                )
            }
        }
    }

    "campos opcionales vacios se convierten en null" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Pregunta")
            vm.onRespuestaChange("Respuesta")
            vm.onAlternativasChange("   ")
            vm.onRetroChange("   ")

            vm.crearPregunta()

            advanceUntilIdle()

            coVerify(exactly = 1) {

                api.crearPregunta(
                    10L,
                    match {
                        it.alternativas == null &&
                                it.retroalimentacion == null
                    }
                )
            }
        }
    }

    "error al crear pregunta" {

        coEvery {
            api.crearPregunta(10L, any())
        } throws RuntimeException("Sin conexión")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Pregunta")
            vm.onRespuestaChange("Respuesta")

            vm.crearPregunta()

            advanceUntilIdle()

            vm.form.value.creada shouldBe false
            vm.form.value.cargando shouldBe false
            vm.form.value.error shouldBe "Sin conexión"
        }
    }

    "reintentar creacion despues de error" {

        coEvery {
            api.crearPregunta(10L, any())
        } throws RuntimeException("Sin conexión")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Pregunta")
            vm.onRespuestaChange("Respuesta")

            vm.crearPregunta()
            advanceUntilIdle()

            vm.form.value.creada shouldBe false

            coEvery {
                api.crearPregunta(10L, any())
            } returns pregunta1

            vm.crearPregunta()
            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.error shouldBe null
            vm.form.value.cargando shouldBe false
        }
    }

    "no permite crear nuevamente mientras guarda" {

        coEvery {
            api.crearPregunta(10L, any())
        } coAnswers {

            delay(1000)

            pregunta1
        }

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Pregunta")
            vm.onRespuestaChange("Respuesta")

            vm.crearPregunta()

            runCurrent()

            vm.form.value.cargando shouldBe true

            vm.crearPregunta()

            advanceUntilIdle()

            coVerify(exactly = 1) {
                api.crearPregunta(10L, any())
            }

            vm.form.value.creada shouldBe true
        }
    }

    // ==========================================
    // EDITAR PREGUNTAS
    // ==========================================

    "editar pregunta carga datos en formulario" {

        val vm = PreguntaViewModel()

        vm.editarPregunta(pregunta1)

        val form = vm.form.value

        form.editandoId shouldBe 1L
        form.enunciado shouldBe pregunta1.enunciado
        form.tipo shouldBe pregunta1.tipo
        form.alternativas shouldBe "4|5|6"
        form.respuestaCorrecta shouldBe "5"
        form.retroalimentacion shouldBe "Muy bien"
        form.orden shouldBe 1
    }

    "editar pregunta con campos opcionales nulos" {

        val vm = PreguntaViewModel()

        vm.editarPregunta(pregunta2)

        vm.form.value.editandoId shouldBe 2L
        vm.form.value.tipo shouldBe "DESARROLLO"
        vm.form.value.alternativas shouldBe ""
        vm.form.value.retroalimentacion shouldBe ""
    }

    "actualizar pregunta correctamente" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.editarPregunta(pregunta1)

            vm.onEnunciadoChange("¿Cuánto es 3 + 3?")
            vm.onRespuestaChange("6")

            vm.crearPregunta()

            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.cargando shouldBe false
            vm.form.value.error shouldBe null

            coVerify(exactly = 1) {

                api.actualizarPregunta(
                    1L,
                    pregunta1.copy(
                        enunciado = "¿Cuánto es 3 + 3?",
                        respuestaCorrecta = "6"
                    )
                )
            }

            coVerify(exactly = 0) {
                api.crearPregunta(any(), any())
            }
        }
    }

    "error al actualizar pregunta" {

        coEvery {
            api.actualizarPregunta(1L, any())
        } throws RuntimeException("Error de actualización")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.editarPregunta(pregunta1)
            vm.crearPregunta()

            advanceUntilIdle()

            vm.form.value.creada shouldBe false
            vm.form.value.cargando shouldBe false

            vm.form.value.error shouldBe
                    "Error de actualización"
        }
    }

    "no permite editar otra pregunta mientras guarda" {

        coEvery {
            api.crearPregunta(10L, any())
        } coAnswers {

            delay(1000)

            pregunta1
        }

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.onEnunciadoChange("Pregunta nueva")
            vm.onRespuestaChange("Respuesta")

            vm.crearPregunta()

            runCurrent()

            vm.editarPregunta(pregunta2)

            vm.form.value.editandoId shouldBe null

            vm.form.value.enunciado shouldBe
                    "Pregunta nueva"

            advanceUntilIdle()
        }
    }

    "resetForm cancela modo edicion" {

        val vm = PreguntaViewModel()

        vm.editarPregunta(pregunta1)

        vm.resetForm()

        vm.form.value.editandoId shouldBe null
        vm.form.value.enunciado shouldBe ""
        vm.form.value.creada shouldBe false
    }

    // ==========================================
    // ELIMINAR PREGUNTAS
    // ==========================================

    "eliminar pregunta actualiza listado" {

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            coEvery {
                api.getPreguntas(10L)
            } returns listOf(pregunta2)

            vm.eliminarPregunta(1L)

            advanceUntilIdle()

            vm.preguntas.value shouldBe
                    listOf(pregunta2)

            coVerify(exactly = 1) {
                api.eliminarPregunta(1L)
            }

            coVerify(exactly = 2) {
                api.getPreguntas(10L)
            }
        }
    }

    "error al eliminar pregunta" {

        coEvery {
            api.eliminarPregunta(1L)
        } throws RuntimeException("No se pudo eliminar")

        val vm = PreguntaViewModel()

        runTest {

            vm.cargarPreguntas(10L)
            advanceUntilIdle()

            vm.eliminarPregunta(1L)

            advanceUntilIdle()

            vm.error.value shouldBe "No se pudo eliminar"
            vm.preguntas.value shouldBe preguntas
        }
    }

    "eliminar sin actividad seleccionada no recarga" {

        val vm = PreguntaViewModel()

        runTest {

            vm.eliminarPregunta(1L)

            advanceUntilIdle()

            coVerify(exactly = 1) {
                api.eliminarPregunta(1L)
            }

            coVerify(exactly = 0) {
                api.getPreguntas(any())
            }
        }
    }
})