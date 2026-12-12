package com.example.mpaz_neb.viewmodels

import com.example.mpaz_neb.data.model.RegistroResponse
import com.example.mpaz_neb.repository.AuthRepository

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

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest : StringSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // ==========================================
    // 1. CAMPOS VACÍOS
    // ==========================================

    "registro con campos vacios muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "El alias es obligatorio"

            vm.estado.value.registroExitoso shouldBe false

            coVerify(exactly = 0) {
                repository.registrar(
                    any(), any(), any(), any(), any()
                )
            }
        }
    }

    // ==========================================
    // 2. CONTRASEÑA VACÍA
    // ==========================================

    "registro sin contrasena muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "La contraseña es obligatoria"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 3. CONTRASEÑA CORTA
    // ==========================================

    "registro con contrasena corta muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123")
        vm.onConfirmarClaveChange("123")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "La contraseña debe tener al menos 6 caracteres"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 4. CONTRASEÑAS DIFERENTES
    // ==========================================

    "registro con contrasenias que no coinciden muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("654321")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Las contraseñas no coinciden"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 5. ESTUDIANTE SIN CURSO
    // ==========================================

    "registro de estudiante sin curso muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Debes seleccionar un curso"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 6. CURSO INVÁLIDO
    // ==========================================

    "registro de estudiante con curso invalido muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(5)
        vm.onSeccionChange("A")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Debes seleccionar un curso"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 7. ESTUDIANTE SIN SECCIÓN
    // ==========================================

    "registro de estudiante sin seccion muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Debes seleccionar una sección"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 8. SECCIÓN INVÁLIDA
    // ==========================================

    "registro con seccion invalida muestra error" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)
        vm.onSeccionChange("AB")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Debes seleccionar una sección"

            vm.estado.value.registroExitoso shouldBe false
        }
    }

    // ==========================================
    // 9. REGISTRO EXITOSO DE ESTUDIANTE
    // ==========================================

    "registro exitoso cambia registroExitoso a true" {

        val repository = mockk<AuthRepository>()

        coEvery {
            repository.registrar(
                "nuevo_usuario",
                "123456",
                "ESTUDIANTE",
                1,
                "A"
            )
        } returns RegistroResponse(
            mensaje = "Usuario registrado exitosamente",
            id = 2L,
            alias = "nuevo_usuario",
            rol = "ESTUDIANTE",
            curso = 1,
            seccion = "A"
        )

        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)
        vm.onSeccionChange("A")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.registroExitoso shouldBe true

            vm.estado.value.mensajeExito shouldBe
                    "Usuario registrado exitosamente"

            vm.estado.value.cargando shouldBe false
            vm.estado.value.error shouldBe null

            coVerify(exactly = 1) {
                repository.registrar(
                    "nuevo_usuario",
                    "123456",
                    "ESTUDIANTE",
                    1,
                    "A"
                )
            }
        }
    }

    // ==========================================
    // 10. REGISTRO EXITOSO DE DOCENTE
    // ==========================================

    "registro de docente no requiere curso ni seccion" {

        val repository = mockk<AuthRepository>()

        coEvery {
            repository.registrar(
                "nuevo_docente",
                "123456",
                "DOCENTE",
                null,
                null
            )
        } returns RegistroResponse(
            mensaje = "Usuario registrado exitosamente",
            id = 3L,
            alias = "nuevo_docente",
            rol = "DOCENTE"
        )

        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_docente")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("DOCENTE")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.registroExitoso shouldBe true
            vm.estado.value.error shouldBe null
            vm.estado.value.cargando shouldBe false

            coVerify(exactly = 1) {
                repository.registrar(
                    "nuevo_docente",
                    "123456",
                    "DOCENTE",
                    null,
                    null
                )
            }
        }
    }

    // ==========================================
    // 11. ERROR DEL SERVIDOR
    // ==========================================

    "registro con error 400 muestra mensaje correspondiente" {

        val repository = mockk<AuthRepository>()

        coEvery {
            repository.registrar(
                any(), any(), any(), any(), any()
            )
        } throws RuntimeException("HTTP 400")

        val vm = RegistroViewModel(repository)

        vm.onAliasChange("usuario_existente")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)
        vm.onSeccionChange("A")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "El alias ya está registrado o los datos son inválidos"

            vm.estado.value.registroExitoso shouldBe false
            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 12. ERROR DE CONEXIÓN
    // ==========================================

    "registro sin conexion muestra error" {

        val repository = mockk<AuthRepository>()

        coEvery {
            repository.registrar(
                any(), any(), any(), any(), any()
            )
        } throws RuntimeException("Error de conexión")

        val vm = RegistroViewModel(repository)

        vm.onAliasChange("nuevo_usuario")
        vm.onClaveChange("123456")
        vm.onConfirmarClaveChange("123456")
        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)
        vm.onSeccionChange("A")

        runTest {

            vm.registrar()
            advanceUntilIdle()

            vm.estado.value.error shouldBe
                    "Error de conexión"

            vm.estado.value.registroExitoso shouldBe false
            vm.estado.value.cargando shouldBe false
        }
    }

    // ==========================================
    // 13. CAMBIO DE ROL
    // ==========================================

    "cambiar rol elimina curso y seccion anteriores" {

        val repository = mockk<AuthRepository>()
        val vm = RegistroViewModel(repository)

        vm.onRolChange("ESTUDIANTE")
        vm.onCursoChange(1)
        vm.onSeccionChange("A")

        vm.onRolChange("DOCENTE")

        vm.estado.value.rol shouldBe "DOCENTE"
        vm.estado.value.curso shouldBe null
        vm.estado.value.seccion shouldBe ""
        vm.estado.value.error shouldBe null
    }
})