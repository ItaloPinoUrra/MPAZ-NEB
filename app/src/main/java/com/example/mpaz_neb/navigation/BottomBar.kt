
package com.example.mpaz_neb.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomBarItem(
    val titulo: String,
    val ruta: String,
    val icono: ImageVector
)

@Composable
fun BottomBar(
    rutaActual: String?,
    rutaInicio: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomBarItem(
            "Inicio",
            rutaInicio,
            Icons.Filled.Home
        ),
        BottomBarItem(
            "Módulos",
            "modulos",
            Icons.Filled.MenuBook
        ),
        BottomBarItem(
            "Perfil",
            "perfil",
            Icons.Filled.Person
        )
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        items.forEach { item ->

            val seleccionado = when (item.titulo) {
                "Inicio" -> rutaActual == rutaInicio ||
                        rutaActual == "inicio"

                "Módulos" -> rutaActual in listOf(
                    "modulos",
                    "catalogo",
                    "lecturas"
                )

                else -> rutaActual == item.ruta
            }

            NavigationBarItem(
                selected = seleccionado,
                onClick = {
                    if (rutaActual != item.ruta) {
                        onNavigate(item.ruta)
                    }

                },
                icon = {
                    Icon(
                        imageVector = item.icono,
                        contentDescription = item.titulo
                    )
                },
                label = {
                    Text(item.titulo)
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor =
                        MaterialTheme.colorScheme.primary,
                    selectedTextColor =
                        MaterialTheme.colorScheme.primary,
                    indicatorColor =
                        MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor =
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
