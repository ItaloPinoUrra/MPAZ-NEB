package com.example.mpaz_neb.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.data.model.ResultadoDetalle
import com.example.mpaz_neb.data.model.RespuestaDetalle
import com.example.mpaz_neb.viewmodels.ResultadosPersonalViewModel

import java.util.Locale

private val VerdeCorrecto = Color(0xFF16803C)
private val RojoIncorrecto = Color(0xFFC62828)
private val AmarilloPendiente = Color(0xFF9A6700)
private val AzulTexto = Color(0xFF24364B)
private val GrisFondo = Color(0xFFF3F5F7)

// ==========================================
// PANTALLA PRINCIPAL
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosPersonalScreen(
    navController: NavController,
    viewModel: ResultadosPersonalViewModel,
    actividadId: Long,
    usuarioId: Long,
    rol: String
) {

    val estado by viewModel.estado.collectAsState()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var resultadoSeleccionado by rememberSaveable(
        actividadId,
        usuarioId
    ) {
        mutableStateOf<Long?>(null)
    }

    var preguntaSeleccionada by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val respuestaSeleccionada =
        estado.detalle?.respuestas?.find {
            it.preguntaId == preguntaSeleccionada
        }

    // ===== CARGAR RESULTADOS =====

    LaunchedEffect(actividadId, usuarioId) {

        viewModel.cargarResultados(
            actividadId,
            usuarioId
        )
    }

    // ===== CARGAR DETALLE =====

    LaunchedEffect(
        resultadoSeleccionado,
        usuarioId
    ) {

        resultadoSeleccionado?.let {

            viewModel.cargarDetalle(
                it,
                usuarioId
            )
        }
    }

    // ===== EVALUACIÓN GUARDADA =====

    LaunchedEffect(
        estado.mensajeEvaluacion,
        estado.guardandoEvaluacion
    ) {

        if (
            estado.mensajeEvaluacion != null &&
            !estado.guardandoEvaluacion
        ) {

            preguntaSeleccionada = null

            snackbarHostState.showSnackbar(
                estado.mensajeEvaluacion.orEmpty()
            )
        }
    }

    // ===== NAVEGACIÓN =====

    val volver: () -> Unit = {

        if (!estado.guardandoEvaluacion) {

            when {

                preguntaSeleccionada != null -> {

                    preguntaSeleccionada = null

                    viewModel.limpiarMensajesEvaluacion()
                }

                resultadoSeleccionado != null -> {

                    resultadoSeleccionado = null

                    viewModel.cerrarDetalle()
                }

                else -> {

                    navController.navigateUp()
                }
            }
        }
    }

    BackHandler(
        enabled =
            resultadoSeleccionado != null ||
                    estado.guardandoEvaluacion
    ) {

        volver()
    }

    // ===== FILTRAR RESULTADOS =====

    val resultadosFiltrados =
        estado.resultados.filter {

            estado.filtro == "TODOS" ||
                    it.estado == estado.filtro
        }

    // ==========================================
    // DIÁLOGO DE EVALUACIÓN
    // ==========================================

    if (
        rol == "DOCENTE" &&
        respuestaSeleccionada != null &&
        resultadoSeleccionado != null
    ) {

        DialogoEvaluacionDocente(

            respuesta = respuestaSeleccionada,

            guardando = estado.guardandoEvaluacion,

            error = estado.errorEvaluacion,

            onCancelar = {

                if (!estado.guardandoEvaluacion) {

                    preguntaSeleccionada = null

                    viewModel.limpiarMensajesEvaluacion()
                }
            },

            onGuardar = { puntaje, comentario ->

                resultadoSeleccionado?.let { resultadoId ->

                    viewModel.evaluarRespuesta(

                        resultadoId = resultadoId,

                        preguntaId =
                            respuestaSeleccionada.preguntaId,

                        docenteId = usuarioId,

                        rol = rol,

                        puntaje = puntaje,

                        retroalimentacion = comentario
                    )
                }
            }
        )
    }

    // ==========================================
    // ESTRUCTURA DE LA PANTALLA
    // ==========================================

    Scaffold(

        snackbarHost = {

            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        topBar = {

            TopAppBar(

                title = {

                    Text(

                        if (resultadoSeleccionado == null)
                            "Resultados de actividad"
                        else
                            "Respuestas del estudiante"
                    )
                },

                navigationIcon = {

                    IconButton(

                        onClick = volver,

                        enabled =
                            !estado.guardandoEvaluacion

                    ) {

                        Icon(

                            Icons.AutoMirrored.Filled.ArrowBack,

                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {

            // ==========================================
            // DETALLE INDIVIDUAL
            // ==========================================

            if (resultadoSeleccionado != null) {

                when {

                    estado.cargandoDetalle -> {

                        CargandoResultadosPersonal()
                    }

                    estado.errorDetalle != null -> {

                        ErrorResultadosPersonal(

                            mensaje =
                                estado.errorDetalle.orEmpty(),

                            onReintentar = {

                                resultadoSeleccionado?.let {

                                    viewModel.cargarDetalle(
                                        it,
                                        usuarioId
                                    )
                                }
                            }
                        )
                    }

                    estado.detalle != null -> {

                        DetalleResultadoPersonal(

                            detalle = estado.detalle!!,

                            rol = rol,

                            guardando =
                                estado.guardandoEvaluacion,

                            errorEvaluacion =
                                if (
                                    preguntaSeleccionada == null
                                )
                                    estado.errorEvaluacion
                                else
                                    null,

                            onEvaluar = { respuesta ->

                                if (
                                    rol == "DOCENTE" &&
                                    !estado.guardandoEvaluacion
                                ) {

                                    viewModel
                                        .limpiarMensajesEvaluacion()

                                    preguntaSeleccionada =
                                        respuesta.preguntaId
                                }
                            }
                        )
                    }

                    else -> {

                        CargandoResultadosPersonal()
                    }
                }

            } else {

                // ==========================================
                // LISTADO DE RESULTADOS
                // ==========================================

                when {

                    estado.cargando -> {

                        CargandoResultadosPersonal()
                    }

                    estado.error != null -> {

                        ErrorResultadosPersonal(

                            mensaje =
                                estado.error.orEmpty(),

                            onReintentar = {

                                viewModel.cargarResultados(
                                    actividadId,
                                    usuarioId
                                )
                            }
                        )
                    }

                    else -> {

                        LazyColumn(

                            modifier =
                                Modifier.fillMaxSize(),

                            contentPadding =
                                PaddingValues(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)

                        ) {

                            // ===== INFORMACIÓN GENERAL =====

                            item {

                                estado.resumen?.let { resumen ->

                                    Card(

                                        modifier =
                                            Modifier.fillMaxWidth(),

                                        colors =
                                            CardDefaults.cardColors(

                                                containerColor =
                                                    MaterialTheme
                                                        .colorScheme
                                                        .surface
                                            )

                                    ) {

                                        Column(

                                            modifier =
                                                Modifier.padding(20.dp),

                                            verticalArrangement =
                                                Arrangement.spacedBy(8.dp)

                                        ) {

                                            Text(

                                                text =
                                                    resumen.actividadNombre,

                                                style =
                                                    MaterialTheme
                                                        .typography
                                                        .headlineSmall,

                                                fontWeight =
                                                    FontWeight.Bold
                                            )

                                            Text(

                                                text = when (
                                                    resumen.estadoActividad
                                                ) {

                                                    "DISPONIBLE" ->
                                                        "Actividad disponible"

                                                    "CERRADA" ->
                                                        "Actividad cerrada"

                                                    else ->
                                                        resumen.estadoActividad
                                                },

                                                color =
                                                    MaterialTheme
                                                        .colorScheme
                                                        .onSurfaceVariant
                                            )

                                            TextButton(

                                                onClick = {

                                                    viewModel.cargarResultados(
                                                        actividadId,
                                                        usuarioId
                                                    )
                                                }

                                            ) {

                                                Text(
                                                    "Actualizar resultados"
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // ===== ESTADÍSTICAS =====

                            item {

                                estado.resumen?.let { resumen ->

                                    Column(

                                        verticalArrangement =
                                            Arrangement.spacedBy(10.dp)

                                    ) {

                                        Row(

                                            horizontalArrangement =
                                                Arrangement.spacedBy(10.dp)

                                        ) {

                                            IndicadorResultado(

                                                titulo = "Entregas",

                                                valor =
                                                    resumen.totalEntregas
                                                        .toString(),

                                                modifier =
                                                    Modifier.weight(1f)
                                            )

                                            IndicadorResultado(

                                                titulo = "Evaluadas",

                                                valor =
                                                    resumen.evaluadas
                                                        .toString(),

                                                modifier =
                                                    Modifier.weight(1f)
                                            )
                                        }

                                        Row(

                                            horizontalArrangement =
                                                Arrangement.spacedBy(10.dp)

                                        ) {

                                            IndicadorResultado(

                                                titulo = "Pendientes",

                                                valor =
                                                    resumen.pendientes
                                                        .toString(),

                                                modifier =
                                                    Modifier.weight(1f)
                                            )

                                            IndicadorResultado(

                                                titulo = "Promedio final",

                                                valor =
                                                    resumen.promedioPorcentaje
                                                        ?.let {

                                                            String.format(
                                                                Locale.getDefault(),
                                                                "%.1f%%",
                                                                it
                                                            )

                                                        } ?: "—",

                                                modifier =
                                                    Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                if (estado.resumen == null) {

                                    TextButton(

                                        onClick = {

                                            viewModel.cargarResultados(
                                                actividadId,
                                                usuarioId
                                            )
                                        }

                                    ) {

                                        Text(
                                            "Actualizar estadísticas"
                                        )
                                    }
                                }
                            }

                            // ===== FILTROS =====

                            item {

                                Text(

                                    text =
                                        "Entregas de estudiantes",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleLarge,

                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            item {

                                Row(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    horizontalArrangement =
                                        Arrangement.spacedBy(6.dp)

                                ) {

                                    FilterChip(

                                        selected =
                                            estado.filtro == "TODOS",

                                        onClick = {

                                            viewModel.cambiarFiltro(
                                                "TODOS"
                                            )
                                        },

                                        label = {

                                            Text("Todas")
                                        }
                                    )

                                    FilterChip(

                                        selected =
                                            estado.filtro == "EVALUADA",

                                        onClick = {

                                            viewModel.cambiarFiltro(
                                                "EVALUADA"
                                            )
                                        },

                                        label = {

                                            Text("Evaluadas")
                                        }
                                    )

                                    FilterChip(

                                        selected =
                                            estado.filtro == "PENDIENTE",

                                        onClick = {

                                            viewModel.cambiarFiltro(
                                                "PENDIENTE"
                                            )
                                        },

                                        label = {

                                            Text("Pendientes")
                                        }
                                    )
                                }
                            }

                            // ===== SIN ENTREGAS =====

                            if (
                                resultadosFiltrados.isEmpty()
                            ) {

                                item {

                                    Card(

                                        modifier =
                                            Modifier.fillMaxWidth()

                                    ) {

                                        Text(

                                            text =
                                                if (
                                                    estado.resultados.isEmpty()
                                                )
                                                    "Todavía no hay estudiantes " +
                                                            "que hayan entregado " +
                                                            "esta actividad."
                                                else
                                                    "No hay entregas para " +
                                                            "el filtro seleccionado.",

                                            modifier =
                                                Modifier.padding(20.dp),

                                            color =
                                                MaterialTheme
                                                    .colorScheme
                                                    .onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // ===== LISTADO DE ESTUDIANTES =====

                            items(

                                items = resultadosFiltrados,

                                key = { it.id }

                            ) { resultado ->

                                TarjetaResultadoPersonal(

                                    resultado = resultado,

                                    rol = rol,

                                    onVerRespuestas = {

                                        resultadoSeleccionado =
                                            resultado.id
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

// ==========================================
// INDICADORES DE RESULTADOS
// ==========================================

@Composable
private fun IndicadorResultado(

    titulo: String,

    valor: String,

    modifier: Modifier = Modifier

) {

    Card(

        modifier = modifier,

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )

    ) {

        Column(

            modifier =
                Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(6.dp)

        ) {

            Text(

                text = valor,

                style =
                    MaterialTheme.typography.headlineMedium,

                fontWeight = FontWeight.Bold,

                color = AzulTexto
            )

            Text(

                text = titulo,

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ==========================================
// TARJETA DEL ESTUDIANTE
// ==========================================

@Composable
private fun TarjetaResultadoPersonal(

    resultado: ResultadoResponse,

    rol: String,

    onVerRespuestas: () -> Unit

) {

    val evaluada =
        resultado.estado == "EVALUADA"

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        ),

        elevation = CardDefaults.cardElevation(

            defaultElevation = 1.dp
        )

    ) {

        Column(

            modifier =
                Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Column(

                    modifier =
                        Modifier.weight(1f)

                ) {

                    Text(

                        text =
                            resultado.estudiante,

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(

                        text =
                            if (evaluada)
                                "Evaluada"
                            else
                                "Pendiente de revisión",

                        color =
                            if (evaluada)
                                VerdeCorrecto
                            else
                                AmarilloPendiente,

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                }

                Text(

                    text =
                        "${resultado.puntajeObtenido}/" +
                                "${resultado.puntajeMaximo}",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    fontWeight =
                        FontWeight.Bold
                )
            }

            Text(

                text =
                    "Fecha de entrega: " +
                            resultado.fecha
                                .replace("T", " ")
                                .take(16),

                style =
                    MaterialTheme.typography.bodySmall
            )

            if (!evaluada) {

                Text(

                    text = "Puntaje provisional",

                    color = AmarilloPendiente,

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }

            Button(

                onClick = onVerRespuestas,

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                Text(

                    if (
                        rol == "DOCENTE" &&
                        !evaluada
                    )
                        "Revisar respuestas"
                    else
                        "Ver respuestas"
                )
            }
        }
    }
}

// ==========================================
// DETALLE DE RESULTADO
// ==========================================

@Composable
private fun DetalleResultadoPersonal(

    detalle: ResultadoDetalle,

    rol: String,

    guardando: Boolean,

    errorEvaluacion: String?,

    onEvaluar: (RespuestaDetalle) -> Unit

) {

    val resultado = detalle.resultado

    val evaluada =
        resultado.estado == "EVALUADA"

    val pendientes =
        detalle.respuestas.count {
            !it.revisada
        }

    val correctas =
        detalle.respuestas.count {
            it.revisada &&
                    it.correcta == true
        }

    val incorrectas =
        detalle.respuestas.count {
            it.revisada &&
                    it.correcta == false
        }

    val progreso =

        if (resultado.puntajeMaximo > 0) {

            (
                    resultado.puntajeObtenido.toFloat() /
                            resultado.puntajeMaximo.toFloat()
                    ).coerceIn(0f, 1f)

        } else {

            0f
        }

    LazyColumn(

        modifier =
            Modifier.fillMaxSize(),

        contentPadding =
            PaddingValues(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        // ===== INFORMACIÓN DEL ESTUDIANTE =====

        item {

            Card(

                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    CardDefaults.cardColors(

                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )

            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)

                ) {

                    Text(

                        text =
                            resultado.estudiante,

                        style =
                            MaterialTheme.typography.headlineSmall,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Text(
                        resultado.actividadNombre
                    )

                    Text(

                        text =
                            "${resultado.puntajeObtenido} / " +
                                    "${resultado.puntajeMaximo} puntos",

                        style =
                            MaterialTheme.typography.headlineMedium,

                        fontWeight =
                            FontWeight.Bold
                    )

                    LinearProgressIndicator(

                        progress = { progreso },

                        modifier =
                            Modifier.fillMaxWidth()
                    )

                    Text(

                        text =
                            if (evaluada)
                                "Actividad evaluada"
                            else
                                "Puntaje provisional",

                        color =
                            if (evaluada)
                                VerdeCorrecto
                            else
                                AmarilloPendiente,

                        fontWeight =
                            FontWeight.Medium
                    )

                    Text(

                        text =
                            "Entrega: " +
                                    resultado.fecha
                                        .replace("T", " ")
                                        .take(16),

                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    HorizontalDivider()

                    Row(

                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceEvenly

                    ) {

                        ContadorRespuestas(

                            titulo = "Correctas",

                            cantidad = correctas,

                            color = VerdeCorrecto
                        )

                        ContadorRespuestas(

                            titulo = "Incorrectas",

                            cantidad = incorrectas,

                            color = RojoIncorrecto
                        )

                        ContadorRespuestas(

                            titulo = "Pendientes",

                            cantidad = pendientes,

                            color = AmarilloPendiente
                        )
                    }
                }
            }
        }

        // ===== MENSAJE DE REVISIÓN =====

        if (pendientes > 0) {

            item {

                Surface(

                    modifier =
                        Modifier.fillMaxWidth(),

                    color =
                        Color(0xFFFFF3CD),

                    shape =
                        MaterialTheme.shapes.medium

                ) {

                    Text(

                        text =
                            if (rol == "DOCENTE")
                                "Hay $pendientes respuesta(s) " +
                                        "pendiente(s) de evaluación manual."
                            else
                                "Hay $pendientes respuesta(s) " +
                                        "pendiente(s) de revisión docente.",

                        modifier =
                            Modifier.padding(16.dp),

                        color =
                            AmarilloPendiente
                    )
                }
            }
        }

        // ===== ERROR DE ACTUALIZACIÓN =====

        if (!errorEvaluacion.isNullOrBlank()) {

            item {

                Text(

                    text = errorEvaluacion,

                    color =
                        MaterialTheme.colorScheme.error
                )
            }
        }

        // ===== TÍTULO =====

        item {

            Text(

                text = "Respuestas individuales",

                style =
                    MaterialTheme.typography.titleLarge,

                fontWeight =
                    FontWeight.Bold
            )
        }

        // ===== RESPUESTAS =====

        items(

            count = detalle.respuestas.size,

            key = { indice ->

                detalle.respuestas[indice].preguntaId
            }

        ) { indice ->

            val respuesta =
                detalle.respuestas[indice]

            TarjetaRespuestaPersonal(

                numero = indice + 1,

                respuesta = respuesta,

                rol = rol,

                guardando = guardando,

                onEvaluar = {

                    onEvaluar(respuesta)
                }
            )
        }
    }
}

// ==========================================
// CONTADORES DE RESPUESTAS
// ==========================================

@Composable
private fun ContadorRespuestas(

    titulo: String,

    cantidad: Int,

    color: Color

) {

    Column(

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(4.dp)

    ) {

        Text(

            text =
                cantidad.toString(),

            style =
                MaterialTheme.typography.headlineSmall,

            fontWeight =
                FontWeight.Bold,

            color = color
        )

        Text(

            text = titulo,

            style =
                MaterialTheme.typography.bodySmall
        )
    }
}

// ==========================================
// TARJETA DE RESPUESTA INDIVIDUAL
// ==========================================

@Composable
private fun TarjetaRespuestaPersonal(

    numero: Int,

    respuesta: RespuestaDetalle,

    rol: String,

    guardando: Boolean,

    onEvaluar: () -> Unit

) {

    val esDesarrollo =
        respuesta.tipo == "DESARROLLO"

    val colorEstado = when {

        !respuesta.revisada ->
            AmarilloPendiente

        respuesta.correcta == true ->
            VerdeCorrecto

        respuesta.correcta == false ->
            RojoIncorrecto

        else ->
            AzulTexto
    }

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme.colorScheme.surface
            ),

        elevation =
            CardDefaults.cardElevation(

                defaultElevation = 1.dp
            )

    ) {

        Column(

            modifier =
                Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Text(

                text =
                    "$numero. ${respuesta.enunciado}",

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight =
                    FontWeight.Bold
            )

            Text(

                text =
                    if (esDesarrollo)
                        "Pregunta de desarrollo"
                    else
                        "Pregunta de alternativa",

                style =
                    MaterialTheme.typography.bodySmall,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            // ===== RESPUESTA DEL ESTUDIANTE =====

            Text(

                text = "Respuesta del estudiante",

                fontWeight =
                    FontWeight.Medium
            )

            Surface(

                modifier =
                    Modifier.fillMaxWidth(),

                color = GrisFondo,

                shape =
                    MaterialTheme.shapes.medium

            ) {

                Text(

                    text = respuesta.respuesta,

                    modifier =
                        Modifier.padding(12.dp)
                )
            }

            // ===== RESPUESTA ESPERADA =====

            respuesta.respuestaCorrecta

                ?.takeIf {

                    it.isNotBlank()
                }

                ?.let {

                    Text(

                        text =
                            if (esDesarrollo)
                                "Respuesta esperada"
                            else
                                "Respuesta correcta",

                        fontWeight =
                            FontWeight.Medium
                    )

                    Text(it)
                }

            HorizontalDivider()

            // ===== ESTADO Y PUNTAJE =====

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = when {

                        !respuesta.revisada ->
                            "Pendiente de revisión"

                        respuesta.correcta == true ->
                            "Correcta"

                        respuesta.correcta == false ->
                            "Incorrecta"

                        else ->
                            "Revisada"
                    },

                    color = colorEstado,

                    fontWeight =
                        FontWeight.Bold,

                    modifier =
                        Modifier.weight(1f)
                )

                Text(

                    text =
                        "${respuesta.puntajeObtenido ?: "—"}/" +
                                "${respuesta.puntajeMaximo}",

                    fontWeight =
                        FontWeight.Bold
                )
            }

            // ===== RETROALIMENTACIÓN =====

            respuesta.retroalimentacion

                ?.takeIf {

                    it.isNotBlank()
                }

                ?.let {

                    Text(

                        text = "Retroalimentación",

                        fontWeight =
                            FontWeight.Medium
                    )

                    Text(

                        text = it,

                        style =
                            MaterialTheme.typography.bodyMedium
                    )
                }

            // ===== EVALUACIÓN DOCENTE =====

            if (
                esDesarrollo &&
                rol == "DOCENTE"
            ) {

                Button(

                    onClick = onEvaluar,

                    enabled =
                        !guardando,

                    modifier =
                        Modifier.fillMaxWidth()

                ) {

                    Text(

                        if (respuesta.revisada)
                            "Editar evaluación"
                        else
                            "Evaluar respuesta"
                    )
                }
            }

            // ===== INFORMACIÓN PARA ASISTENTE =====

            if (
                esDesarrollo &&
                rol == "ASISTENTE" &&
                !respuesta.revisada
            ) {

                Text(

                    text =
                        "Esta respuesta debe ser " +
                                "evaluada por un docente.",

                    color =
                        AmarilloPendiente,

                    style =
                        MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ==========================================
// DIÁLOGO DE EVALUACIÓN DOCENTE
// ==========================================

@Composable
private fun DialogoEvaluacionDocente(

    respuesta: RespuestaDetalle,

    guardando: Boolean,

    error: String?,

    onCancelar: () -> Unit,

    onGuardar: (Int, String) -> Unit

) {

    var puntaje by rememberSaveable(
        respuesta.preguntaId
    ) {

        mutableStateOf(

            respuesta.puntajeObtenido
                ?.toString() ?: ""
        )
    }

    var comentario by rememberSaveable(
        respuesta.preguntaId
    ) {

        mutableStateOf(

            if (respuesta.revisada)
                respuesta.retroalimentacion.orEmpty()
            else
                ""
        )
    }

    val puntajeNumerico =
        puntaje.toIntOrNull()

    val puntajeValido =
        puntajeNumerico != null &&
                puntajeNumerico in 0..respuesta.puntajeMaximo

    val comentarioValido =
        comentario.length <= 1000

    AlertDialog(

        onDismissRequest = {

            if (!guardando) {

                onCancelar()
            }
        },

        title = {

            Text(

                if (respuesta.revisada)
                    "Editar evaluación"
                else
                    "Evaluar respuesta"
            )
        },

        text = {

            LazyColumn(

                modifier =
                    Modifier.heightIn(max = 440.dp),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                item {

                    Text(

                        text = respuesta.enunciado,

                        fontWeight =
                            FontWeight.Bold
                    )
                }

                item {

                    Text(

                        text = "Respuesta del estudiante",

                        fontWeight =
                            FontWeight.Medium
                    )

                    Surface(

                        modifier =
                            Modifier.fillMaxWidth(),

                        color = GrisFondo,

                        shape =
                            MaterialTheme.shapes.medium

                    ) {

                        Text(

                            text = respuesta.respuesta,

                            modifier =
                                Modifier.padding(12.dp)
                        )
                    }
                }

                respuesta.respuestaCorrecta

                    ?.takeIf {

                        it.isNotBlank()
                    }

                    ?.let { esperada ->

                        item {

                            Text(

                                text = "Respuesta esperada",

                                fontWeight =
                                    FontWeight.Medium
                            )

                            Text(esperada)
                        }
                    }

                item {

                    HorizontalDivider()

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(

                        text = "Asignar puntaje",

                        fontWeight =
                            FontWeight.Bold
                    )
                }

                // ===== PUNTAJE DE 0 O 1 =====

                if (respuesta.puntajeMaximo == 1) {

                    item {

                        Row(

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            RadioButton(

                                selected =
                                    puntaje == "1",

                                onClick = {

                                    puntaje = "1"
                                },

                                enabled =
                                    !guardando
                            )

                            Text(

                                text =
                                    "Correcta — 1 punto",

                                color =
                                    VerdeCorrecto
                            )
                        }

                        Row(

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            RadioButton(

                                selected =
                                    puntaje == "0",

                                onClick = {

                                    puntaje = "0"
                                },

                                enabled =
                                    !guardando
                            )

                            Text(

                                text =
                                    "Incorrecta — 0 puntos",

                                color =
                                    RojoIncorrecto
                            )
                        }
                    }

                } else {

                    // ===== OTROS PUNTAJES =====

                    item {

                        OutlinedTextField(

                            value = puntaje,

                            onValueChange = { nuevoValor ->

                                if (
                                    nuevoValor.all {
                                        it.isDigit()
                                    } &&
                                    nuevoValor.length <= 9
                                ) {

                                    puntaje = nuevoValor
                                }
                            },

                            label = {

                                Text("Puntaje obtenido")
                            },

                            supportingText = {

                                Text(

                                    "Entre 0 y " +
                                            respuesta.puntajeMaximo
                                )
                            },

                            isError =
                                puntaje.isNotEmpty() &&
                                        !puntajeValido,

                            enabled =
                                !guardando,

                            singleLine = true,

                            modifier =
                                Modifier.fillMaxWidth()
                        )
                    }
                }

                // ===== RETROALIMENTACIÓN =====

                item {

                    OutlinedTextField(

                        value = comentario,

                        onValueChange = {

                            comentario = it
                        },

                        label = {

                            Text("Retroalimentación")
                        },

                        placeholder = {

                            Text(

                                "Escribe una observación " +
                                        "para el estudiante"
                            )
                        },

                        supportingText = {

                            Text(

                                "${comentario.length}/1000 caracteres"
                            )
                        },

                        minLines = 3,

                        maxLines = 5,

                        enabled =
                            !guardando,

                        isError =
                            !comentarioValido,

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }

                // ===== MENSAJE DE ERROR =====

                if (!error.isNullOrBlank()) {

                    item {

                        Text(

                            text = error,

                            color =
                                MaterialTheme.colorScheme.error,

                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // ===== GUARDANDO =====

                if (guardando) {

                    item {

                        LinearProgressIndicator(

                            modifier =
                                Modifier.fillMaxWidth()
                        )

                        Text(

                            text = "Guardando evaluación...",

                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },

        confirmButton = {

            Button(

                onClick = {

                    puntajeNumerico?.let {

                        onGuardar(
                            it,
                            comentario.trim()
                        )
                    }
                },

                enabled =
                    puntajeValido &&
                            comentarioValido &&
                            !guardando

            ) {

                Text(

                    if (guardando)
                        "Guardando..."
                    else
                        "Guardar"
                )
            }
        },

        dismissButton = {

            TextButton(

                onClick = onCancelar,

                enabled =
                    !guardando

            ) {

                Text("Cancelar")
            }
        }
    )
}

// ==========================================
// INDICADOR DE CARGA
// ==========================================

@Composable
private fun CargandoResultadosPersonal() {

    Box(

        modifier =
            Modifier.fillMaxSize(),

        contentAlignment =
            Alignment.Center

    ) {

        CircularProgressIndicator()
    }
}

// ==========================================
// CONTROL DE ERRORES
// ==========================================

@Composable
private fun ErrorResultadosPersonal(

    mensaje: String,

    onReintentar: () -> Unit

) {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center

    ) {

        Text(

            text = mensaje,

            color =
                MaterialTheme.colorScheme.error
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(

            onClick = onReintentar

        ) {

            Text("Reintentar")
        }
    }
}