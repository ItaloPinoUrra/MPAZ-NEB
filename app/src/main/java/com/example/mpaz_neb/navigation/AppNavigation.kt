package com.example.mpaz_neb.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState

import com.example.mpaz_neb.sesion.SesionManager
import com.example.mpaz_neb.ui.screens.*
import com.example.mpaz_neb.viewmodels.*

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val context = LocalContext.current

    val sesionManager = remember {
        SesionManager(context)
    }

    val sesion by sesionManager.sesion.collectAsState(
        initial = null
    )

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val rutaActual = backStackEntry?.destination?.route

    val rutaInicio = when (sesion?.rol) {

        "ADMIN" -> "home_admin"

        "DOCENTE" -> "home_docente"

        "ASISTENTE" -> "home_asistente"

        "ESTUDIANTE" -> "home_estudiante"

        else -> "inicio"
    }

    val mostrarBottomBar =
        sesion?.rol != null &&
                rutaActual in listOf(
            "inicio",
            "home_admin",
            "home_docente",
            "home_asistente",
            "home_estudiante",
            "modulos",
            "catalogo",
            "catalogo/{modulo}",
            "lecturas",
            "perfil"
        )

    Scaffold(

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        bottomBar = {

            if (mostrarBottomBar) {

                BottomBar(

                    rutaActual =
                        if (rutaActual == "catalogo/{modulo}")
                            "catalogo"
                        else
                            rutaActual,

                    rutaInicio = rutaInicio,

                    onNavigate = { ruta ->

                        navController.navigate(ruta) {

                            popUpTo(rutaInicio) {

                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }
        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = "login",

            modifier = Modifier.padding(innerPadding)

        ) {

            // ===== INICIO DE SESIÓN =====

            composable("login") {

                val vm: LoginViewModel = viewModel()

                LoginScreen(navController, vm)
            }

            // ===== INICIO ADMINISTRADOR =====

            composable("home_admin") {

                InicioScreen(navController)
            }

            // ===== INICIO DOCENTE =====

            composable("home_docente") {

                InicioScreen(navController)
            }

            // ===== INICIO ASISTENTE =====

            composable("home_asistente") {

                InicioScreen(navController)
            }

            // ===== INICIO ESTUDIANTE =====

            composable("home_estudiante") {

                InicioScreen(navController)
            }

            // ===== INICIO GENERAL =====

            composable("inicio") {

                InicioScreen(navController)
            }

            // ===== MÓDULOS =====

            composable("modulos") {

                ModulosScreen(navController)
            }

            // ===== PERFIL =====

            composable("perfil") {

                PerfilScreen(navController)
            }

            // ===== REGISTRO PÚBLICO =====

            composable("registro") {

                val vm: RegistroViewModel = viewModel()

                RegistroScreen(navController, vm)
            }

            // ===== REGISTRO ADMINISTRATIVO =====

            composable("registro_admin") {

                if (sesion?.rol == "ADMIN") {

                    val vm: RegistroViewModel = viewModel()

                    RegistroScreen(
                        navController,
                        vm,
                        esRegistroAdmin = true
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== CATÁLOGO GENERAL =====

            composable("catalogo") {

                if (
                    sesion?.rol in listOf(
                        "DOCENTE",
                        "ASISTENTE"
                    )
                ) {

                    val vm: ActividadViewModel = viewModel()

                    CatalogoScreen(
                        navController,
                        vm,
                        rol = sesion?.rol
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== CATÁLOGO POR MÓDULO =====

            composable(

                route = "catalogo/{modulo}",

                arguments = listOf(

                    navArgument("modulo") {

                        type = NavType.StringType
                    }
                )

            ) { entrada ->

                val modulo =
                    entrada.arguments?.getString("modulo")

                if (
                    sesion?.rol in listOf(
                        "DOCENTE",
                        "ASISTENTE"
                    ) &&
                    modulo in listOf(
                        "LECTURA",
                        "MATEMATICA"
                    )
                ) {

                    val vm: ActividadViewModel = viewModel()

                    CatalogoScreen(
                        navController,
                        vm,
                        modulo,
                        sesion?.rol
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== ACTIVIDADES DEL ESTUDIANTE =====

            composable(

                route = "asignadas/{modulo}",

                arguments = listOf(

                    navArgument("modulo") {

                        type = NavType.StringType
                    }
                )

            ) { entrada ->

                val modulo =
                    entrada.arguments?.getString("modulo")

                val usuarioId = sesion?.id

                if (
                    sesion?.rol == "ESTUDIANTE" &&
                    usuarioId != null &&
                    modulo != null &&
                    modulo in listOf(
                        "LECTURA",
                        "MATEMATICA"
                    )
                ) {

                    val vm: ActividadViewModel = viewModel()

                    ActividadesAsignadasScreen(
                        navController,
                        vm,
                        usuarioId,
                        modulo
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== RESOLVER ACTIVIDAD =====

            composable(

                route = "resolver/{actividadId}",

                arguments = listOf(

                    navArgument("actividadId") {

                        type = NavType.LongType
                    }
                )

            ) { entrada ->

                val actividadId =
                    entrada.arguments?.getLong(
                        "actividadId"
                    ) ?: 0L

                val usuarioId = sesion?.id

                if (
                    sesion?.rol == "ESTUDIANTE" &&
                    usuarioId != null
                ) {

                    val vm: ResolverActividadViewModel =
                        viewModel()

                    ResolverActividadScreen(
                        navController,
                        vm,
                        actividadId,
                        usuarioId
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== RESULTADOS DOCENTE Y ASISTENTE =====

            composable(

                route = "resultados_personal/{actividadId}",

                arguments = listOf(

                    navArgument("actividadId") {

                        type = NavType.LongType
                    }
                )

            ) { entrada ->

                val actividadId =
                    entrada.arguments?.getLong(
                        "actividadId"
                    ) ?: 0L

                val usuarioId = sesion?.id

                val rol = sesion?.rol

                if (
                    usuarioId != null &&
                    rol != null &&
                    rol in listOf(
                        "DOCENTE",
                        "ASISTENTE"
                    )
                ) {

                    val vm: ResultadosPersonalViewModel =
                        viewModel()

                    ResultadosPersonalScreen(

                        navController = navController,

                        viewModel = vm,

                        actividadId = actividadId,

                        usuarioId = usuarioId,

                        rol = rol
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== LECTURAS SUGERIDAS =====

            composable("lecturas") {

                val vm: BookViewModel = viewModel()

                LecturasSugeridasScreen(
                    navController,
                    vm
                )
            }

            // ===== CREAR ACTIVIDAD =====

            composable("formulario_actividad") {

                if (sesion?.rol == "DOCENTE") {

                    val vm: ActividadViewModel = viewModel()

                    FormularioActividadScreen(
                        navController,
                        vm
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }

            // ===== GESTIONAR PREGUNTAS =====

            composable(

                route = "preguntas/{actividadId}",

                arguments = listOf(

                    navArgument("actividadId") {

                        type = NavType.LongType
                    }
                )

            ) { entrada ->

                val actividadId =
                    entrada.arguments?.getLong(
                        "actividadId"
                    ) ?: 0L

                if (sesion?.rol == "DOCENTE") {

                    val vm: PreguntaViewModel = viewModel()

                    PreguntasScreen(
                        navController,
                        vm,
                        actividadId
                    )

                } else {

                    Text("Acceso no disponible")
                }
            }
        }
    }
}