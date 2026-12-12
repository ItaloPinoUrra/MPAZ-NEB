
package com.example.mpaz_neb.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(

    // Colores institucionales principales
    primary = MpazColorPrincipal,
    onPrimary = MpazColorLetra,

    primaryContainer = MpazColorFondoSecundario,
    onPrimaryContainer = MpazColorLetra,

    // Colores institucionales secundarios
    secondary = MpazColorAmarillo,
    onSecondary = MpazColorLetra,

    secondaryContainer = MpazColorPrincipal,
    onSecondaryContainer = MpazColorLetra,

    tertiary = MpazColorAmarillo,
    onTertiary = MpazColorLetra,

    tertiaryContainer = MpazColorFondoSecundario,
    onTertiaryContainer = MpazColorLetra,

    // Fondo general
    background = MpazColorFondo,
    onBackground = MpazColorLetra,

    // Tarjetas y superficies
    surface = MpazColorBlanco,
    onSurface = MpazColorLetra,

    surfaceVariant = MpazColorFondoSecundario,
    onSurfaceVariant = MpazColorTextoSecundario,

    surfaceTint = MpazColorBlanco,

    // Contenedores
    surfaceContainerLowest = MpazColorBlanco,
    surfaceContainerLow = MpazColorBlanco,
    surfaceContainer = MpazColorBlanco,
    surfaceContainerHigh = MpazColorFondoSecundario,
    surfaceContainerHighest = MpazColorFondoSecundario,

    // Bordes y divisores
    outline = MpazColorBorde,
    outlineVariant = MpazColorBorde,

    // Superficies inversas
    inverseSurface = MpazColorLetra,
    inverseOnSurface = MpazColorBlanco,
    inversePrimary = MpazColorPrincipal
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun MPAZNEBTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
