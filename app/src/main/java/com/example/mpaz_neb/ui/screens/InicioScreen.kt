
package com.example.mpaz_neb.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_neb.R
import com.example.mpaz_neb.sesion.SesionManager

@Composable
fun InicioScreen(navController: NavController) {

    val context = LocalContext.current
    val sesionManager = remember {
        SesionManager(context)
    }

    val sesion by sesionManager.sesion.collectAsState(
        initial = null
    )

    val rol = sesion?.rol
    val alias = sesion?.alias ?: ""

    val nombreRol = when (rol) {
        "ADMIN" -> "Administrador"
        "DOCENTE" -> "Docente"
        "ASISTENTE" -> "Asistente de aula"
        "ESTUDIANTE" -> "Estudiante"
        else -> ""
    }

    // Colores originales del tema del proyecto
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

        // Encabezado institucional
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "Logo del colegio",
                modifier = Modifier.size(52.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.width(12.dp))

            Column {

                Text(
                    text = "MPAZ NEB",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colores.onBackground
                )

                Text(
                    text = "Aprendizaje y refuerzo",
                    style = MaterialTheme.typography.bodySmall,
                    color = colores.onSurfaceVariant
                )
            }
        }

        // Bienvenida personalizada
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = "Tu espacio educativo",
                color = colores.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Hola, $alias",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colores.onBackground
            )

            Text(
                text = nombreRol,
                color = colores.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Tarjeta principal de bienvenida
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = colores.onPrimary,
                    modifier = Modifier.size(42.dp)
                )

                Text(
                    text = "Aprendemos juntos",
                    color = colores.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Cada pequeño paso es una nueva " +
                            "oportunidad para crecer.",
                    color = colores.onPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Acciones disponibles según el rol
        Text(
            text = "Acciones rápidas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = colores.onBackground
        )

        when (rol) {

            // ADMINISTRADOR
            "ADMIN" -> {

                AccionInicio(
                    titulo = "Registrar usuario",
                    descripcion = "Crea nuevas cuentas del sistema.",
                    icono = Icons.Filled.Group,
                    onClick = {
                        navController.navigate("registro_admin")
                    }
                )
            }

            // DOCENTE
            "DOCENTE" -> {

                AccionInicio(
                    titulo = "Crear actividad",
                    descripcion = "Diseña material pedagógico.",
                    icono = Icons.Filled.AddCircleOutline,
                    onClick = {
                        navController.navigate(
                            "formulario_actividad"
                        )
                    }
                )

                AccionInicio(
                    titulo = "Catálogo de actividades",
                    descripcion = "Consulta el material disponible.",
                    icono = Icons.Filled.MenuBook,
                    onClick = {
                        navController.navigate("catalogo")
                    }
                )
            }

            // ASISTENTE DE AULA
            "ASISTENTE" -> {

                AccionInicio(
                    titulo = "Actividades pedagógicas",
                    descripcion = "Explora el material de refuerzo.",
                    icono = Icons.Filled.Assignment,
                    onClick = {
                        navController.navigate("modulos")
                    }
                )
            }

            // ESTUDIANTE
            "ESTUDIANTE" -> {
                AccionInicio(
                    titulo = "Mis actividades",
                    descripcion = "Consulta las actividades de Lectura y Matemática asignadas a tu curso.",
                    icono = Icons.Filled.MenuBook,
                    onClick = {
                        navController.navigate("modulos") {
                            launchSingleTop = true
                        }
                    }
                )
            }

            else -> {

                if (sesion == null) {
                    CircularProgressIndicator(
                        color = colores.primary
                    )
                } else {
                    Text(
                        text = "No se encontró un rol válido.",
                        color = colores.error
                    )
                }
            }
        }
    }
}

// Componente reutilizable para las acciones rápidas
@Composable
private fun AccionInicio(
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
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Contenedor del icono
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = colores.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colores.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            // Información de la acción
            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = titulo,
                    fontWeight = FontWeight.SemiBold,
                    color = colores.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = descripcion,
                    color = colores.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Indicador de navegación
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Ingresar",
                tint = colores.outline
            )
        }
    }
}
