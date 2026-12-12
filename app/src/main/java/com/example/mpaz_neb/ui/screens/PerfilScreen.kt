
package com.example.mpaz_neb.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_neb.sesion.SesionManager
import kotlinx.coroutines.launch

@Composable
fun PerfilScreen(navController: NavController) {

    val context = LocalContext.current

    val sesionManager = remember {
        SesionManager(context)
    }

    val sesion by sesionManager.sesion.collectAsState(
        initial = null
    )

    val scope = rememberCoroutineScope()
    val colores = MaterialTheme.colorScheme

    var mostrarDialogo by remember {
        mutableStateOf(false)
    }

    var cerrandoSesion by remember {
        mutableStateOf(false)
    }

    val alias = sesion?.alias ?: ""

    val nombreRol = when (sesion?.rol) {
        "ADMIN" -> "Administrador"
        "DOCENTE" -> "Docente"
        "ASISTENTE" -> "Asistente de aula"
        "ESTUDIANTE" -> "Estudiante"
        else -> "Sin rol asignado"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {

        // Encabezado
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = "Mi perfil",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colores.onBackground
            )

            Text(
                text = "Información y configuración de tu cuenta",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )
        }

        if (sesion == null || cerrandoSesion) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (alias.isBlank()) {

            Text(
                text = "No hay una sesión activa.",
                color = colores.onSurfaceVariant
            )

            Button(
                onClick = {
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar sesión")
            }

        } else {

            // Avatar e información principal
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = CircleShape,
                    color = colores.primaryContainer
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Avatar",
                            tint = colores.onPrimaryContainer,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Text(
                    text = alias,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colores.onBackground
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colores.primaryContainer
                ) {

                    Text(
                        text = nombreRol,
                        modifier = Modifier.padding(
                            horizontal = 18.dp,
                            vertical = 7.dp
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = colores.onPrimaryContainer
                    )
                }
            }

            // Información personal
            Text(
                text = "Información personal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colores.onBackground
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colores.surface,
                    contentColor = colores.onSurface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    DatoPerfil(
                        icono = Icons.Filled.Person,
                        titulo = "Nombre de usuario",
                        valor = alias
                    )

                    HorizontalDivider(
                        color = colores.outlineVariant
                    )

                    DatoPerfil(
                        icono = Icons.Filled.Badge,
                        titulo = "ID de usuario",
                        valor = sesion?.id?.toString() ?: "-"
                    )

                    HorizontalDivider(
                        color = colores.outlineVariant
                    )


                    DatoPerfil(
                        icono = Icons.Filled.Shield,
                        titulo = "Tipo de cuenta",
                        valor = nombreRol
                    )
                    if (sesion?.rol == "ESTUDIANTE") {

                        HorizontalDivider(
                            color = colores.outlineVariant
                        )

                        val curso = sesion?.curso
                        val seccion = sesion?.seccion

                        DatoPerfil(
                            icono = Icons.Filled.School,
                            titulo = "Curso",
                            valor = if (curso != null && !seccion.isNullOrBlank()) {
                                "${curso}° Básico $seccion"
                            } else {
                                "Sin curso asignado"
                            }
                        )
                    }

                }
            }

            // Configuración de cuenta
            Text(
                text = "Configuración de cuenta",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colores.onBackground
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colores.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    DatoPerfil(
                        icono = Icons.Filled.Edit,
                        titulo = "Editar perfil",
                        valor = "Próximamente"
                    )

                    HorizontalDivider(
                        color = colores.outlineVariant
                    )

                    DatoPerfil(
                        icono = Icons.Filled.Lock,
                        titulo = "Cambiar contraseña",
                        valor = "Próximamente"
                    )
                }
            }

            // Botón de cierre de sesión
            OutlinedButton(
                onClick = {
                    mostrarDialogo = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colores.error
                )
            ) {

                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = "Cerrar sesión",
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Información institucional
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "MPAZ NEB",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colores.onSurfaceVariant
                )

                Text(
                    text = "Escuela Escritora Marcela Paz",
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }
        }
    }

    // Confirmación de cierre de sesión
    if (mostrarDialogo) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogo = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    tint = colores.error
                )
            },
            title = {
                Text("Cerrar sesión")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas cerrar sesión?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        mostrarDialogo = false
                        cerrandoSesion = true

                        scope.launch {

                            sesionManager.cerrarSesion()

                            navController.navigate("login") {

                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }

                                launchSingleTop = true
                            }
                        }
                    }
                ) {

                    Text(
                        text = "Cerrar sesión",
                        color = colores.error
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarDialogo = false
                    }
                ) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// Componente reutilizable para mostrar datos
@Composable
private fun DatoPerfil(
    icono: ImageVector,
    titulo: String,
    valor: String
) {

    val colores = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    color = colores.primaryContainer,
                    shape = RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colores.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = colores.onSurfaceVariant
            )

            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = colores.onSurface
            )
        }
    }
}
