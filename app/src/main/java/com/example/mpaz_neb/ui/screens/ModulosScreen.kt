

package com.example.mpaz_neb.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

@Composable
fun ModulosScreen(navController: NavController) {

    val context = LocalContext.current

    val sesionManager = remember {
        SesionManager(context)
    }

    val sesion by sesionManager.sesion.collectAsState(
        initial = null
    )

    val colores = MaterialTheme.colorScheme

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
                text = "Módulos",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colores.onBackground
            )

            Text(
                text = "Explora los espacios de aprendizaje.",
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )
        }

        // Tarjeta principal
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colores.primary,
                contentColor = colores.onPrimary
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp)
                )

                Text(
                    text = "Aprende y descubre",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Explora los recursos educativos " +
                            "disponibles para tu perfil.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        when (sesion?.rol) {


            "DOCENTE", "ASISTENTE" -> {

                Text(
                    text = "Áreas de aprendizaje",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onBackground
                )

                TarjetaModulo(
                    titulo = "Lectura",
                    descripcion =
                        "Comprensión lectora y vocabulario",
                    icono = Icons.Filled.MenuBook,
                    onClick = {
                        navController.navigate("catalogo/LECTURA")
                    }
                )

                TarjetaModulo(
                    titulo = "Matemática",
                    descripcion =
                        "Números, operaciones y problemas",
                    icono = Icons.Filled.Calculate,
                    onClick = {
                        navController.navigate("catalogo/MATEMATICA")
                    }
                )

                TarjetaModulo(
                    titulo = "Lecturas sugeridas",
                    descripcion =
                        "Explora nuevos libros y recursos",
                    icono = Icons.Filled.LibraryBooks,
                    onClick = {
                        navController.navigate("lecturas")
                    }
                )
            }


            "ESTUDIANTE" -> {

                Text(
                    text = "Mis recursos educativos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onBackground
                )

                TarjetaModulo(
                    titulo = "Lectura",
                    descripcion = "Actividades de comprensión lectora",
                    icono = Icons.Filled.MenuBook,
                    onClick = { navController.navigate("asignadas/LECTURA") }
                )

                TarjetaModulo(
                    titulo = "Matemática",
                    descripcion = "Números, operaciones y problemas",
                    icono = Icons.Filled.Calculate,
                    onClick = { navController.navigate("asignadas/MATEMATICA") }
                )

                TarjetaModulo(
                    titulo = "Lecturas sugeridas",
                    descripcion =
                        "Descubre nuevos libros y refuerza tu lectura.",
                    icono = Icons.Filled.LibraryBooks,
                    onClick = {
                        navController.navigate("lecturas")
                    }
                )
            }

            "ADMIN" -> {

                EstadoModulo(
                    icono = Icons.Filled.AdminPanelSettings,
                    titulo = "Administración del sistema",
                    descripcion =
                        "La gestión pedagógica corresponde " +
                                "al docente y al asistente de aula."
                )
            }

            else -> {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colores.primary
                    )
                }
            }
        }
    }
}

// Tarjeta reutilizable para los módulos
@Composable
private fun TarjetaModulo(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    onClick: () -> Unit
) {

    val colores = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colores.surface,
            contentColor = colores.onSurface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = colores.primaryContainer,
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colores.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface
                )

                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Ingresar",
                tint = colores.outline
            )
        }
    }
}

// Estado informativo para administrador y estudiante
@Composable
private fun EstadoModulo(
    icono: ImageVector,
    titulo: String,
    descripcion: String
) {

    val colores = MaterialTheme.colorScheme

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
            modifier = Modifier.padding(22.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colores.primary,
                modifier = Modifier.size(36.dp)
            )

            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = colores.onSurfaceVariant
            )
        }
    }
}
