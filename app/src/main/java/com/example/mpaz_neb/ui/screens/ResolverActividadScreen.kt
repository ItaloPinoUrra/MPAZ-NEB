package com.example.mpaz_neb.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.viewmodels.ResolverActividadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResolverActividadScreen(
    navController: NavController,
    vm: ResolverActividadViewModel,
    actividadId: Long,
    usuarioId: Long
) {

    val estado by vm.estado.collectAsState()

    var mostrarConfirmacion by rememberSaveable {
        mutableStateOf(false)
    }

    var mostrarSalida by rememberSaveable {
        mutableStateOf(false)
    }

    val respondidas = estado.preguntas.count {

        !estado.respuestas[it.id].isNullOrBlank()
    }

    val total = estado.preguntas.size

    val todasRespondidas =
        total > 0 && respondidas == total

    val solicitarSalida: () -> Unit = {

        if (!estado.enviando) {

            if (estado.resultado == null &&
                estado.respuestas.values.any { it.isNotBlank() }
            ) {

                mostrarSalida = true

            } else {

                navController.navigateUp()
            }
        }
    }

    BackHandler(
        enabled = estado.enviando ||
                (estado.resultado == null &&
                        estado.respuestas.values.any { it.isNotBlank() })
    ) {
        solicitarSalida()
    }

    LaunchedEffect(actividadId, usuarioId) {

        vm.cargar(actividadId, usuarioId)
    }

    // ===== CONFIRMAR ENTREGA =====

    if (mostrarConfirmacion) {

        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacion = false
            },

            title = {
                Text("¿Finalizar actividad?")
            },

            text = {
                Text(
                    "Tus respuestas serán guardadas. " +
                            "Después de finalizar no podrás modificarlas."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        mostrarConfirmacion = false

                        vm.finalizarActividad(
                            actividadId,
                            usuarioId
                        )
                    }
                ) {
                    Text("Entregar")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        mostrarConfirmacion = false
                    }
                ) {
                    Text("Seguir respondiendo")
                }
            }
        )
    }

    // ===== CONFIRMAR SALIDA =====

    if (mostrarSalida) {

        AlertDialog(
            onDismissRequest = {
                mostrarSalida = false
            },

            title = {
                Text("¿Salir de la actividad?")
            },

            text = {
                Text(
                    "Las respuestas que todavía no has " +
                            "entregado se perderán."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        mostrarSalida = false

                        navController.navigateUp()
                    }
                ) {
                    Text("Salir")
                }
            },

            dismissButton = {

                Button(
                    onClick = {
                        mostrarSalida = false
                    }
                ) {
                    Text("Continuar")
                }
            }
        )
    }

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        if (estado.resultado != null)
                            "Resultado"
                        else
                            "Resolver actividad"
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = solicitarSalida,
                        enabled = !estado.enviando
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

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding),

            contentPadding = PaddingValues(24.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            when {

                estado.cargando -> {

                    item {

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                estado.error != null -> {

                    item {

                        Text(
                            text = estado.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = {

                                vm.cargar(
                                    actividadId,
                                    usuarioId
                                )
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                estado.resultado != null -> {

                    item {

                        estado.resultado?.let { resultado ->

                            ResultadoFinalCard(
                                resultado = resultado,
                                onVolver = {
                                    navController.navigateUp()
                                }
                            )
                        }
                    }
                }

                else -> {

                    // ===== ENCABEZADO =====

                    item {

                        Text(
                            text = estado.actividad
                                ?.nombre.orEmpty(),

                            style = MaterialTheme
                                .typography.headlineSmall
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = estado.actividad
                                ?.instrucciones.orEmpty()
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text(
                            "Respondidas: $respondidas / $total"
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        LinearProgressIndicator(

                            progress = {

                                if (total > 0)
                                    respondidas.toFloat() / total
                                else
                                    0f
                            },

                            modifier = Modifier.fillMaxWidth()
                        )

                        if (total == 0) {

                            Text(
                                "Esta actividad aún no tiene preguntas."
                            )
                        }
                    }

                    // ===== PREGUNTAS =====

                    itemsIndexed(

                        items = estado.preguntas,

                        key = { _, pregunta ->
                            pregunta.id
                        }

                    ) { indice, pregunta ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(

                                modifier = Modifier.padding(16.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)

                            ) {

                                Text(

                                    text = "${indice + 1}. " +
                                            pregunta.enunciado,

                                    style = MaterialTheme
                                        .typography.titleMedium
                                )

                                val respuesta =
                                    estado.respuestas[pregunta.id]
                                        .orEmpty()

                                if (pregunta.tipo == "ALTERNATIVA") {

                                    val opciones =
                                        pregunta.alternativas
                                            .orEmpty()
                                            .split('|')
                                            .map { it.trim() }
                                            .filter { it.isNotEmpty() }
                                            .distinct()

                                    opciones.forEach { opcion ->

                                        Row(

                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .selectable(

                                                    selected =
                                                        respuesta == opcion,

                                                    enabled =
                                                        !estado.enviando,

                                                    onClick = {

                                                        vm.responder(
                                                            pregunta.id,
                                                            opcion
                                                        )
                                                    }
                                                ),

                                            verticalAlignment =
                                                Alignment.CenterVertically

                                        ) {

                                            RadioButton(

                                                selected =
                                                    respuesta == opcion,

                                                enabled =
                                                    !estado.enviando,

                                                onClick = null
                                            )

                                            Text(
                                                text = opcion,

                                                modifier =
                                                    Modifier.padding(12.dp)
                                            )
                                        }
                                    }

                                    if (opciones.isEmpty()) {

                                        Text(
                                            "No hay alternativas configuradas."
                                        )
                                    }

                                } else {

                                    OutlinedTextField(

                                        value = respuesta,

                                        onValueChange = {

                                            vm.responder(
                                                pregunta.id,
                                                it
                                            )
                                        },

                                        enabled = !estado.enviando,

                                        label = {
                                            Text("Tu respuesta")
                                        },

                                        minLines = 3,

                                        modifier =
                                            Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // ===== FINALIZAR ACTIVIDAD =====

                    item {

                        estado.errorEntrega?.let { error ->

                            Text(
                                text = error,

                                color = MaterialTheme
                                    .colorScheme.error
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )
                        }

                        Button(

                            onClick = {
                                mostrarConfirmacion = true
                            },

                            enabled =
                                todasRespondidas &&
                                        !estado.enviando,

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)

                        ) {

                            if (estado.enviando) {

                                CircularProgressIndicator(

                                    modifier = Modifier.size(22.dp),

                                    strokeWidth = 2.dp,

                                    color = MaterialTheme
                                        .colorScheme.onPrimary
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text("Guardando respuestas...")

                            } else {

                                Text("Finalizar actividad")
                            }
                        }

                        if (!todasRespondidas && total > 0) {

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Responde todas las preguntas " +
                                        "para finalizar.",

                                style = MaterialTheme
                                    .typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

// ===== TARJETA DE RESULTADO FINAL =====

@Composable
private fun ResultadoFinalCard(
    resultado: ResultadoResponse,
    onVolver: () -> Unit
) {

    val pendiente = resultado.estado == "PENDIENTE"

    val progreso =

        if (resultado.puntajeMaximo > 0) {

            (
                    resultado.puntajeObtenido.toFloat() /
                            resultado.puntajeMaximo
                    ).coerceIn(0f, 1f)

        } else {

            0f
        }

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
                Arrangement.spacedBy(16.dp)

        ) {

            Icon(

                imageVector = Icons.Default.CheckCircle,

                contentDescription = "Actividad entregada",

                tint = MaterialTheme.colorScheme.primary,

                modifier = Modifier.size(72.dp)
            )

            Text(

                text = "¡Actividad entregada!",

                style = MaterialTheme
                    .typography.headlineSmall,

                textAlign = TextAlign.Center
            )

            Text(
                text = resultado.actividadNombre,
                textAlign = TextAlign.Center
            )

            HorizontalDivider()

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

                style = MaterialTheme
                    .typography.displayMedium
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

                style = MaterialTheme
                    .typography.titleMedium,

                textAlign = TextAlign.Center
            )

            Text(

                text =
                    if (pendiente)
                        "El docente revisará tus respuestas " +
                                "de desarrollo para completar tu puntaje."
                    else
                        "Tus respuestas fueron evaluadas " +
                                "y guardadas correctamente.",

                textAlign = TextAlign.Center
            )

            Button(

                onClick = onVolver,

                modifier = Modifier.fillMaxWidth()

            ) {
                Text("Volver a mis actividades")
            }
        }
    }
}