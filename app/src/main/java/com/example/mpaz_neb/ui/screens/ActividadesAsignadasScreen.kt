package com.example.mpaz_neb.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mpaz_neb.data.model.Actividad
import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.data.model.ResultadoDetalle
import com.example.mpaz_neb.viewmodels.ActividadViewModel
import com.example.mpaz_neb.viewmodels.HistorialViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActividadesAsignadasScreen(
    navController: NavController,
    viewModel: ActividadViewModel,
    usuarioId: Long,
    modulo: String
) {

    val historialVm: HistorialViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()

    val estado by historialVm.estado.collectAsState()

    var pestana by rememberSaveable {
        mutableIntStateOf(0)
    }

    var resultadoSeleccionado by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val mostrandoDetalle =
        resultadoSeleccionado != null

    // Actualizar al ingresar o regresar de una actividad

    LaunchedEffect(usuarioId, modulo) {

        historialVm.cargar(
            usuarioId,
            modulo
        )

        resultadoSeleccionado = null
    }

    val volver: () -> Unit = {

        if (mostrandoDetalle) {

            resultadoSeleccionado = null

            historialVm.cerrarDetalle()

        } else {

            navController.navigateUp()
        }
    }

    BackHandler(
        enabled = mostrandoDetalle
    ) {
        volver()
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(

                        if (mostrandoDetalle) {

                            "Resultado"

                        } else if (modulo == "LECTURA") {

                            "Lectura"

                        } else {

                            "Matemática"
                        }
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = volver
                    ) {

                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)

        ) {

            if (mostrandoDetalle) {

                when {

                    estado.cargandoDetalle -> {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {

                            CircularProgressIndicator()
                        }
                    }

                    estado.errorDetalle != null -> {

                        Column(

                            modifier = Modifier.padding(24.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)

                        ) {

                            Text(

                                text =
                                    estado.errorDetalle.orEmpty(),

                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Button(

                                onClick = {

                                    resultadoSeleccionado?.let {

                                        historialVm.cargarDetalle(
                                            it,
                                            usuarioId
                                        )
                                    }
                                }

                            ) {

                                Text("Reintentar")
                            }
                        }
                    }

                    estado.detalle != null -> {

                        estado.detalle?.let {

                            DetalleResultadoContenido(
                                detalle = it
                            )
                        }
                    }
                }

            } else {

                // ===== ENCABEZADO =====

                Column(

                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 12.dp
                    )

                ) {

                    Text(

                        text = "Mis actividades",

                        style = MaterialTheme
                            .typography.headlineSmall
                    )

                    Text(
                        "Revisa tus actividades y resultados."
                    )

                    TextButton(

                        onClick = {

                            historialVm.cargar(
                                usuarioId,
                                modulo
                            )
                        },

                        enabled = !estado.cargando

                    ) {

                        Text("Actualizar")
                    }
                }

                // ===== PESTAÑAS =====

                TabRow(
                    selectedTabIndex = pestana
                ) {

                    Tab(

                        selected = pestana == 0,

                        onClick = {
                            pestana = 0
                        },

                        text = {

                            Text(
                                "Disponibles " +
                                        "(${estado.disponibles.size})"
                            )
                        }
                    )

                    Tab(

                        selected = pestana == 1,

                        onClick = {
                            pestana = 1
                        },

                        text = {

                            Text(
                                "Realizadas " +
                                        "(${estado.realizadas.size})"
                            )
                        }
                    )
                }

                // ===== CONTENIDO =====

                when {

                    estado.cargando -> {

                        Box(

                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),

                            contentAlignment = Alignment.Center

                        ) {

                            CircularProgressIndicator()
                        }
                    }

                    estado.error != null -> {

                        Column(

                            modifier = Modifier.padding(24.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)

                        ) {

                            Text(

                                text = estado.error.orEmpty(),

                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            Button(

                                onClick = {

                                    historialVm.cargar(
                                        usuarioId,
                                        modulo
                                    )
                                }

                            ) {

                                Text("Reintentar")
                            }
                        }
                    }

                    else -> {

                        LazyColumn(

                            modifier = Modifier.weight(1f),

                            contentPadding =
                                PaddingValues(24.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(16.dp)

                        ) {

                            if (pestana == 0) {

                                // ===== DISPONIBLES =====

                                if (estado.disponibles.isEmpty()) {

                                    item {

                                        Text(
                                            "No tienes actividades " +
                                                    "pendientes en este módulo."
                                        )
                                    }
                                }

                                items(

                                    items = estado.disponibles,

                                    key = { it.id }

                                ) { actividad ->

                                    ActividadDisponibleCard(

                                        actividad = actividad,

                                        onComenzar = {

                                            navController.navigate(
                                                "resolver/${actividad.id}"
                                            )
                                        }
                                    )
                                }

                            } else {

                                // ===== REALIZADAS =====

                                if (estado.realizadas.isEmpty()) {

                                    item {

                                        Text(
                                            "Todavía no has realizado " +
                                                    "actividades en este módulo."
                                        )
                                    }
                                }

                                items(

                                    items = estado.realizadas,

                                    key = { it.id }

                                ) { resultado ->

                                    ActividadRealizadaCard(

                                        resultado = resultado,

                                        onVerResultado = {

                                            resultadoSeleccionado =
                                                resultado.id

                                            historialVm.cargarDetalle(
                                                resultado.id,
                                                usuarioId
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ===== TARJETA ACTIVIDAD DISPONIBLE =====

@Composable
private fun ActividadDisponibleCard(
    actividad: Actividad,
    onComenzar: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(

            modifier = Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Text(

                text = actividad.nombre,

                style = MaterialTheme.typography.titleLarge
            )

            Text(

                text = actividad.nombreCurso
                    ?: "Curso ${actividad.curso ?: ""} " +
                    actividad.seccion.orEmpty()
            )

            actividad.instrucciones
                ?.takeIf { it.isNotBlank() }
                ?.let {

                    Text(it)
                }

            Text(

                text = "Disponible",

                color = Color(0xFF16803C)
            )

            Button(

                onClick = onComenzar,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Comenzar actividad")
            }
        }
    }
}

// ===== TARJETA ACTIVIDAD REALIZADA =====

@Composable
private fun ActividadRealizadaCard(
    resultado: ResultadoResponse,
    onVerResultado: () -> Unit
) {

    val pendiente =
        resultado.estado == "PENDIENTE"

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(

            modifier = Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Icon(

                    imageVector = Icons.Default.CheckCircle,

                    contentDescription = "Actividad realizada",

                    tint = MaterialTheme.colorScheme.primary,

                    modifier = Modifier.size(32.dp)
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Text(

                    text = resultado.actividadNombre,

                    style =
                        MaterialTheme.typography.titleLarge,

                    modifier = Modifier.weight(1f)
                )
            }

            Text(

                text =
                    if (pendiente)
                        "Puntaje provisional"
                    else
                        "Puntaje obtenido"
            )

            Text(

                text = "${resultado.puntajeObtenido}" +
                        " / ${resultado.puntajeMaximo}",

                style = MaterialTheme.typography.headlineMedium
            )

            Text(

                text =

                    if (pendiente)
                        "Pendiente de revisión docente"
                    else
                        "Actividad evaluada",

                color =

                    if (pendiente)
                        Color(0xFF9A6700)
                    else
                        Color(0xFF16803C)
            )

            Text(

                text = "Fecha: " +
                        resultado.fecha
                            .replace("T", " ")
                            .take(16),

                style = MaterialTheme.typography.bodySmall
            )

            Button(

                onClick = onVerResultado,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text("Ver resultado")
            }
        }
    }
}

// ===== DETALLE DEL RESULTADO =====

@Composable
private fun DetalleResultadoContenido(
    detalle: ResultadoDetalle
) {

    val resultado = detalle.resultado

    val pendiente =
        resultado.estado == "PENDIENTE"

    val progreso =

        if (resultado.puntajeMaximo > 0) {

            (
                    resultado.puntajeObtenido.toFloat() /
                            resultado.puntajeMaximo
                    ).coerceIn(0f, 1f)

        } else {

            0f
        }

    LazyColumn(

        modifier = Modifier.fillMaxSize(),

        contentPadding = PaddingValues(24.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        item {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

                    Icon(

                        imageVector = Icons.Default.CheckCircle,

                        contentDescription = "Resultado",

                        tint =
                            MaterialTheme.colorScheme.primary,

                        modifier = Modifier.size(64.dp)
                    )

                    Text(

                        text = resultado.actividadNombre,

                        style = MaterialTheme
                            .typography.headlineSmall
                    )

                    Text(

                        if (pendiente)
                            "Puntaje provisional"
                        else
                            "Puntaje obtenido"
                    )

                    Text(

                        text =
                            "${resultado.puntajeObtenido}" +
                                    " / ${resultado.puntajeMaximo}",

                        style =
                            MaterialTheme.typography.displayMedium
                    )

                    LinearProgressIndicator(

                        progress = { progreso },

                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(

                        text =

                            if (pendiente)
                                "Pendiente de revisión docente"
                            else
                                "Actividad evaluada",

                        color =

                            if (pendiente)
                                Color(0xFF9A6700)
                            else
                                Color(0xFF16803C)
                    )
                }
            }
        }

        item {

            Text(

                text = "Revisión de respuestas",

                style = MaterialTheme.typography.titleLarge
            )
        }

        items(

            items = detalle.respuestas,

            key = { it.preguntaId }

        ) { respuesta ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(

                    modifier = Modifier.padding(18.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    Text(

                        text = respuesta.enunciado,

                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    HorizontalDivider()

                    Text("Tu respuesta:")

                    Text(respuesta.respuesta)

                    if (respuesta.revisada) {

                        respuesta.respuestaCorrecta
                            ?.takeIf { it.isNotBlank() }
                            ?.let {

                                Text("Respuesta esperada:")

                                Text(it)
                            }

                        Text(

                            text = when (respuesta.correcta) {

                                true -> "Correcta"

                                false -> "Incorrecta"

                                null -> "Revisada"
                            },

                            color = when (respuesta.correcta) {

                                true -> Color(0xFF16803C)

                                false ->
                                    MaterialTheme.colorScheme.error

                                null ->
                                    MaterialTheme.colorScheme.onSurface
                            }
                        )

                        Text(

                            text = "Puntaje: " +
                                    "${respuesta.puntajeObtenido ?: 0}" +
                                    " / ${respuesta.puntajeMaximo}"
                        )

                    } else {

                        Text(

                            text = "Pendiente de revisión",

                            color = Color(0xFF9A6700)
                        )
                    }

                    respuesta.retroalimentacion
                        ?.takeIf { it.isNotBlank() }
                        ?.let {

                            HorizontalDivider()

                            Text(

                                text = "Retroalimentación",

                                style = MaterialTheme
                                    .typography.titleSmall
                            )

                            Text(it)
                        }
                }
            }
        }
    }
}