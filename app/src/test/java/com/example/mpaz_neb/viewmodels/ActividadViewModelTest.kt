package com.example.mpaz_neb.viewmodels

import android.content.Context
import android.net.Uri

import com.example.mpaz_neb.data.model.Actividad
import com.example.mpaz_neb.data.remote.ArchivoUploader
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
class ActividadViewModelTest : StringSpec({

    val actividad1 = Actividad(
        id = 1L,
        nombre = "Las vocales",
        modulo = "LECTURA",
        curso = 1,
        seccion = "A",
        dificultad = 1,
        estado = "DISPONIBLE"
    )

    val actividad2 = Actividad(
        id = 2L,
        nombre = "Sumas básicas",
        modulo = "MATEMATICA",
        curso = 1,
        seccion = "A",
        dificultad = 1,
        estado = "DISPONIBLE"
    )

    val actividades = listOf(actividad1, actividad2)

    lateinit var api: MpazNebApi
    lateinit var context: Context

    beforeTest {

        Dispatchers.setMain(StandardTestDispatcher())

        api = mockk<MpazNebApi>()
        context = mockk<Context>(relaxed = true)

        mockkObject(MpazNebInstance)
        mockkObject(ArchivoUploader)

        every {
            MpazNebInstance.api
        } returns api

        coEvery {
            api.getActividades()
        } returns actividades

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } returns listOf(actividad1)

        coEvery {
            api.getActividadesAsignadas(5L, "MATEMATICA")
        } returns listOf(actividad2)

        coEvery {
            api.cerrarActividad(1L)
        } returns actividad1.copy(estado = "CERRADA")

        coEvery {
            api.crearActividad(any())
        } returns actividad1

        coEvery {
            ArchivoUploader.subir(any(), any(), any())
        } returns true
    }

    afterTest {

        unmockkObject(ArchivoUploader)
        unmockkObject(MpazNebInstance)

        Dispatchers.resetMain()
    }

    // ==========================================
    // CONSULTA DE ACTIVIDADES
    // ==========================================

    "estado inicial del formulario correcto" {

        runTest {

            val vm = ActividadViewModel()

            vm.form.value shouldBe FormActividadState()

            vm.cargando.value shouldBe true
            vm.error.value shouldBe null

            advanceUntilIdle()
        }
    }

    "cargar actividades al iniciar ViewModel" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.actividades.value shouldBe actividades
            vm.cargando.value shouldBe false
            vm.error.value shouldBe null

            coVerify(exactly = 1) {
                api.getActividades()
            }
        }
    }

    "cargar catalogo vacio" {

        coEvery {
            api.getActividades()
        } returns emptyList()

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.actividades.value.isEmpty() shouldBe true
            vm.cargando.value shouldBe false
            vm.error.value shouldBe null
        }
    }

    "error al consultar actividades" {

        coEvery {
            api.getActividades()
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.error.value shouldBe "Sin conexión"
            vm.cargando.value shouldBe false
        }
    }

    "error sin mensaje al consultar actividades" {

        coEvery {
            api.getActividades()
        } throws RuntimeException()

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.error.value shouldBe
                    "Error al conectar con el servidor"

            vm.cargando.value shouldBe false
        }
    }

    "reintentar consulta despues de error" {

        coEvery {
            api.getActividades()
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.error.value shouldBe "Sin conexión"

            coEvery {
                api.getActividades()
            } returns actividades

            vm.fetchActividades()

            advanceUntilIdle()

            vm.actividades.value shouldBe actividades
            vm.error.value shouldBe null
            vm.cargando.value shouldBe false
        }
    }

    // ==========================================
    // ACTIVIDADES ASIGNADAS
    // ==========================================

    "consultar actividades asignadas de lectura" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(5L, "LECTURA")

            advanceUntilIdle()

            vm.asignadas.value shouldBe listOf(actividad1)
            vm.cargandoAsignadas.value shouldBe false
            vm.errorAsignadas.value shouldBe null

            coVerify(exactly = 1) {
                api.getActividadesAsignadas(5L, "LECTURA")
            }
        }
    }

    "consultar actividades asignadas de matematica" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(
                5L, "MATEMATICA"
            )

            advanceUntilIdle()

            vm.asignadas.value shouldBe listOf(actividad2)
            vm.cargandoAsignadas.value shouldBe false
            vm.errorAsignadas.value shouldBe null
        }
    }

    "estudiante sin actividades asignadas" {

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } returns emptyList()

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(5L, "LECTURA")

            advanceUntilIdle()

            vm.asignadas.value.isEmpty() shouldBe true
            vm.errorAsignadas.value shouldBe null
            vm.cargandoAsignadas.value shouldBe false
        }
    }

    "error al consultar actividades asignadas" {

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(5L, "LECTURA")

            advanceUntilIdle()

            vm.errorAsignadas.value shouldBe "Sin conexión"
            vm.cargandoAsignadas.value shouldBe false
            vm.asignadas.value.isEmpty() shouldBe true
        }
    }

    "error sin mensaje en actividades asignadas" {

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } throws RuntimeException()

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(5L, "LECTURA")

            advanceUntilIdle()

            vm.errorAsignadas.value shouldBe
                    "No se pudieron cargar las actividades"

            vm.cargandoAsignadas.value shouldBe false
        }
    }

    "cambiar modulo cancela consulta anterior" {

        coEvery {
            api.getActividadesAsignadas(5L, "LECTURA")
        } coAnswers {

            delay(1000)

            listOf(actividad1)
        }

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.fetchActividadesAsignadas(5L, "LECTURA")

            runCurrent()

            vm.cargandoAsignadas.value shouldBe true

            vm.fetchActividadesAsignadas(
                5L, "MATEMATICA"
            )

            advanceUntilIdle()

            vm.asignadas.value shouldBe listOf(actividad2)
            vm.errorAsignadas.value shouldBe null
            vm.cargandoAsignadas.value shouldBe false
        }
    }

    // ==========================================
    // CERRAR ACTIVIDADES
    // ==========================================

    "cerrar actividad correctamente" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.cerrarActividad(1L)

            advanceUntilIdle()

            vm.actividades.value.first {
                it.id == 1L
            }.estado shouldBe "CERRADA"

            vm.actividades.value.first {
                it.id == 2L
            }.estado shouldBe "DISPONIBLE"

            vm.error.value shouldBe null

            coVerify(exactly = 1) {
                api.cerrarActividad(1L)
            }
        }
    }

    "error al cerrar actividad" {

        coEvery {
            api.cerrarActividad(1L)
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.cerrarActividad(1L)

            advanceUntilIdle()

            vm.error.value shouldBe "Sin conexión"
            vm.actividades.value shouldBe actividades
        }
    }

    "error sin mensaje al cerrar actividad" {

        coEvery {
            api.cerrarActividad(1L)
        } throws RuntimeException()

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.cerrarActividad(1L)

            advanceUntilIdle()

            vm.error.value shouldBe
                    "No se pudo cerrar la actividad"
        }
    }

    // ==========================================
    // FORMULARIO DE ACTIVIDADES
    // ==========================================

    "actualizar todos los campos del formulario" {

        runTest {

            val vm = ActividadViewModel()

            vm.onNombreChange("Nueva actividad")
            vm.onModuloChange("MATEMATICA")
            vm.onCursoChange(3)
            vm.onSeccionChange("b")
            vm.onDificultadChange(2)
            vm.onInstruccionesChange("Resolver ejercicios")
            vm.onEstadoChange("BORRADOR")

            val form = vm.form.value

            form.nombre shouldBe "Nueva actividad"
            form.modulo shouldBe "MATEMATICA"
            form.curso shouldBe 3
            form.seccion shouldBe "B"
            form.dificultad shouldBe 2
            form.instrucciones shouldBe "Resolver ejercicios"
            form.estado shouldBe "BORRADOR"

            advanceUntilIdle()
        }
    }

    "seccion se convierte a mayusculas" {

        runTest {

            val vm = ActividadViewModel()

            vm.onSeccionChange("a")

            vm.form.value.seccion shouldBe "A"

            advanceUntilIdle()
        }
    }

    "seccion se limita a dos caracteres" {

        runTest {

            val vm = ActividadViewModel()

            vm.onSeccionChange("abcd")

            vm.form.value.seccion shouldBe "AB"

            advanceUntilIdle()
        }
    }

    "seleccionar y eliminar archivo adjunto" {

        runTest {

            val vm = ActividadViewModel()
            val uri = mockk<Uri>()

            vm.onArchivoChange(uri)

            vm.form.value.archivoUri shouldBe uri

            vm.onArchivoChange(null)

            vm.form.value.archivoUri shouldBe null

            advanceUntilIdle()
        }
    }

    "resetForm restablece todos los campos" {

        runTest {

            val vm = ActividadViewModel()

            vm.onNombreChange("Actividad")
            vm.onModuloChange("MATEMATICA")
            vm.onCursoChange(4)
            vm.onSeccionChange("B")
            vm.onDificultadChange(3)
            vm.onInstruccionesChange("Resolver")
            vm.onEstadoChange("BORRADOR")
            vm.onArchivoChange(mockk<Uri>())

            vm.resetForm()

            vm.form.value shouldBe FormActividadState()

            advanceUntilIdle()
        }
    }

    // ==========================================
    // VALIDACIONES
    // ==========================================

    "no permite crear actividad sin nombre" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.error shouldBe
                    "El nombre es obligatorio"

            vm.form.value.creada shouldBe false

            coVerify(exactly = 0) {
                api.crearActividad(any())
            }
        }
    }

    "no permite nombre compuesto solo por espacios" {

        runTest {

            val vm = ActividadViewModel()

            vm.onNombreChange("   ")
            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.error shouldBe
                    "El nombre es obligatorio"

            coVerify(exactly = 0) {
                api.crearActividad(any())
            }
        }
    }

    "modificar nombre elimina error anterior" {

        runTest {

            val vm = ActividadViewModel()

            vm.crearActividad(context)

            vm.form.value.error shouldBe
                    "El nombre es obligatorio"

            vm.onNombreChange("Las vocales")

            vm.form.value.error shouldBe null

            advanceUntilIdle()
        }
    }

    // ==========================================
    // CREAR ACTIVIDADES
    // ==========================================

    "crear actividad correctamente sin archivo" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Las vocales")
            vm.onModuloChange("LECTURA")
            vm.onCursoChange(1)
            vm.onSeccionChange("A")
            vm.onDificultadChange(1)
            vm.onInstruccionesChange("Identificar vocales")
            vm.onEstadoChange("DISPONIBLE")

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.cargando shouldBe false
            vm.form.value.error shouldBe null

            coVerify(exactly = 1) {

                api.crearActividad(
                    Actividad(
                        id = 0L,
                        nombre = "Las vocales",
                        modulo = "LECTURA",
                        curso = 1,
                        seccion = "A",
                        dificultad = 1,
                        instrucciones = "Identificar vocales",
                        estado = "DISPONIBLE"
                    )
                )
            }

            coVerify(exactly = 0) {
                ArchivoUploader.subir(any(), any(), any())
            }

            coVerify(exactly = 2) {
                api.getActividades()
            }
        }
    }

    "crear actividad con seccion e instrucciones vacias" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Actividad general")

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe true

            coVerify(exactly = 1) {

                api.crearActividad(
                    Actividad(
                        id = 0L,
                        nombre = "Actividad general",
                        modulo = "LECTURA",
                        curso = 1,
                        seccion = null,
                        dificultad = 1,
                        instrucciones = null,
                        estado = "DISPONIBLE"
                    )
                )
            }
        }
    }

    "crear actividad en estado borrador" {

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Actividad pendiente")
            vm.onEstadoChange("BORRADOR")

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe true

            coVerify(exactly = 1) {

                api.crearActividad(
                    match {
                        it.estado == "BORRADOR"
                    }
                )
            }
        }
    }

    "crear actividad con archivo adjunto" {

        runTest {

            val vm = ActividadViewModel()
            val uri = mockk<Uri>()

            advanceUntilIdle()

            vm.onNombreChange("Las vocales")
            vm.onArchivoChange(uri)

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.cargando shouldBe false
            vm.form.value.error shouldBe null

            coVerify(exactly = 1) {
                ArchivoUploader.subir(context, 1L, uri)
            }
        }
    }

    "error al crear actividad" {

        coEvery {
            api.crearActividad(any())
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Las vocales")
            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe false
            vm.form.value.cargando shouldBe false

            vm.form.value.error shouldBe
                    "No se pudo crear: Sin conexión"
        }
    }

    "formulario indica carga durante creacion" {

        coEvery {
            api.crearActividad(any())
        } coAnswers {

            delay(1000)

            actividad1
        }

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Las vocales")
            vm.crearActividad(context)

            runCurrent()

            vm.form.value.cargando shouldBe true

            advanceUntilIdle()

            vm.form.value.cargando shouldBe false
            vm.form.value.creada shouldBe true
        }
    }

    "reintentar creacion despues de un error" {

        coEvery {
            api.crearActividad(any())
        } throws RuntimeException("Sin conexión")

        runTest {

            val vm = ActividadViewModel()

            advanceUntilIdle()

            vm.onNombreChange("Las vocales")
            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe false

            coEvery {
                api.crearActividad(any())
            } returns actividad1

            vm.crearActividad(context)

            advanceUntilIdle()

            vm.form.value.creada shouldBe true
            vm.form.value.error shouldBe null
            vm.form.value.cargando shouldBe false
        }
    }
})