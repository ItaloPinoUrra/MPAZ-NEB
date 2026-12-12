package com.example.mpaz_neb.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

import com.example.mpaz_neb.data.model.Actividad
import com.example.mpaz_neb.viewmodels.ActividadViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(

    navController: NavController,

    viewModel: ActividadViewModel,

    modulo: String? = null,

    rol: String? = null

) {

    val todas by viewModel.actividades.collectAsState()

    val cargando by viewModel.cargando.collectAsState()

    val error by viewModel.error.collectAsState()

    val esDocente = rol == "DOCENTE"

    val esAsistente = rol == "ASISTENTE"

    val puedeCerrar = esDocente || esAsistente

    val context = LocalContext.current

    var pestana by remember {

        mutableIntStateOf(0)
    }

    var actividadSeleccionada by remember {

        mutableStateOf<Actividad?>(null)
    }

    // ===== FILTRAR POR MÓDULO Y ROL =====

    val actividades = todas.filter { act ->

        (
                modulo == null ||
                        act.modulo.equals(
                            modulo,
                            ignoreCase = true
                        )
                ) &&

                (
                        esDocente ||

                                (
                                        esAsistente &&
                                                act.estado in listOf(
                                            "DISPONIBLE",
                                            "CERRADA"
                                        )
                                        )
                        )
    }

    // ===== SEPARAR POR ESTADO =====

    val disponibles = actividades.filter {

        it.estado == "DISPONIBLE"
    }

    val cerradas = actividades.filter {

        it.estado == "CERRADA"
    }

    val borradores = actividades.filter {

        it.estado != "DISPONIBLE" &&
                it.estado != "CERRADA"
    }

    val actividadesVisibles = when (pestana) {

        0 -> disponibles

        1 -> cerradas

        2 -> if (esDocente)
            borradores
        else
            emptyList()

        else -> disponibles
    }

    val titulo = when (modulo) {

        "LECTURA" -> "Lectura"

        "MATEMATICA" -> "Matemática"

        else -> "Catálogo de actividades"
    }

    LaunchedEffect(Unit) {

        viewModel.fetchActividades()
    }

    // ===== CONFIRMAR CIERRE =====

    actividadSeleccionada?.let { actividad ->

        AlertDialog(

            onDismissRequest = {

                actividadSeleccionada = null
            },

            title = {

                Text("Cerrar actividad")
            },

            text = {

                Text(

                    "¿Deseas cerrar la actividad " +
                            "\"${actividad.nombre}\"?\n\n" +

                            "Los estudiantes ya no podrán " +
                            "responderla, pero conservarán " +
                            "sus resultados anteriores.\n\n" +

                            "Esta acción no elimina las " +
                            "preguntas ni las respuestas."
                )
            },

            confirmButton = {

                Button(

                    onClick = {

                        if (
                            puedeCerrar &&
                            actividad.estado == "DISPONIBLE"
                        ) {

                            viewModel.cerrarActividad(
                                actividad.id
                            )
                        }

                        actividadSeleccionada = null
                    },

                    colors = ButtonDefaults.buttonColors(

                        containerColor =
                            MaterialTheme.colorScheme.error,

                        contentColor =
                            MaterialTheme.colorScheme.onError
                    )

                ) {

                    Text("Cerrar actividad")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        actividadSeleccionada = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    // ===== PANTALLA PRINCIPAL =====

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(titulo)
                },

                navigationIcon = {

                    IconButton(

                        onClick = {

                            navController.navigateUp()
                        }

                    ) {

                        Icon(

                            Icons.AutoMirrored.Filled.ArrowBack,

                            contentDescription = "Volver"
                        )
                    }
                }
            )
        },

        floatingActionButton = {

            if (esDocente) {

                FloatingActionButton(

                    onClick = {

                        navController.navigate(
                            "formulario_actividad"
                        )
                    }

                ) {

                    Icon(

                        Icons.Filled.Add,

                        contentDescription = "Crear actividad"
                    )
                }
            }
        }

    ) { innerPadding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {

            // ===== ENCABEZADO =====

            Column(

                modifier = Modifier.padding(

                    horizontal = 24.dp,

                    vertical = 12.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text = "Gestión de actividades",

                    style = MaterialTheme
                        .typography.headlineSmall,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = if (esDocente) {

                        "Administra las actividades y " +
                                "revisa los resultados de tus estudiantes."

                    } else {

                        "Consulta las actividades, revisa " +
                                "los resultados y gestiona su cierre."
                    },

                    style = MaterialTheme.typography.bodyMedium,

                    color = MaterialTheme
                        .colorScheme.onSurfaceVariant
                )

                TextButton(

                    onClick = {

                        viewModel.fetchActividades()
                    },

                    enabled = !cargando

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
                            "Disponibles (${disponibles.size})"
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
                            "Cerradas (${cerradas.size})"
                        )
                    }
                )

                if (esDocente) {

                    Tab(

                        selected = pestana == 2,

                        onClick = {

                            pestana = 2
                        },

                        text = {

                            Text(
                                "Otros (${borradores.size})"
                            )
                        }
                    )
                }
            }

            // ===== CONTENIDO =====

            when {

                cargando -> {

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center

                    ) {

                        CircularProgressIndicator()
                    }
                }

                error != null -> {

                    Column(

                        modifier = Modifier.padding(24.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        Text(

                            text = error.orEmpty(),

                            color = MaterialTheme
                                .colorScheme.error
                        )

                        Button(

                            onClick = {

                                viewModel.fetchActividades()
                            }

                        ) {

                            Text("Reintentar")
                        }
                    }
                }

                actividadesVisibles.isEmpty() -> {

                    Box(

                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),

                        contentAlignment = Alignment.Center

                    ) {

                        Text(

                            text = when (pestana) {

                                0 ->
                                    "No hay actividades disponibles."

                                1 ->
                                    "No hay actividades cerradas."

                                else ->
                                    "No hay borradores ni " +
                                            "actividades desactivadas."
                            },

                            color = MaterialTheme
                                .colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {

                    LazyColumn(

                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentPadding = PaddingValues(

                            start = 16.dp,

                            end = 16.dp,

                            top = 16.dp,

                            bottom = 88.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        items(

                            items = actividadesVisibles,

                            key = { it.id }

                        ) { act ->

                            Card(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                colors = CardDefaults.cardColors(

                                    containerColor =
                                        MaterialTheme
                                            .colorScheme.surface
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

                                    // ===== NOMBRE =====

                                    Text(

                                        text = act.nombre,

                                        style = MaterialTheme
                                            .typography.titleLarge,

                                        fontWeight = FontWeight.Bold
                                    )

                                    // ===== MÓDULO =====

                                    Text(

                                        text = "Módulo: " +

                                                if (
                                                    act.modulo ==
                                                    "LECTURA"
                                                )
                                                    "Lectura"
                                                else
                                                    "Matemática"
                                    )

                                    // ===== CURSO =====

                                    Text(

                                        text = "Curso: " +
                                                (act.nombreCurso ?: "?")
                                    )

                                    // ===== DIFICULTAD =====

                                    Text(

                                        text = "Dificultad: " +
                                                (act.dificultad ?: "-")
                                    )

                                    // ===== ESTADO =====

                                    Surface(

                                        color = when (act.estado) {

                                            "DISPONIBLE" ->
                                                Color(0xFFE4F5E9)

                                            "CERRADA" ->
                                                Color(0xFFE8EDF2)

                                            else ->
                                                Color(0xFFFFF3CD)
                                        },

                                        shape =
                                            MaterialTheme.shapes.small

                                    ) {

                                        Text(

                                            text = when (act.estado) {

                                                "DISPONIBLE" ->
                                                    "Disponible"

                                                "CERRADA" ->
                                                    "Cerrada"

                                                "BORRADOR" ->
                                                    "Borrador"

                                                "DESACTIVADA" ->
                                                    "Desactivada"

                                                else ->
                                                    act.estado
                                            },

                                            color = when (act.estado) {

                                                "DISPONIBLE" ->
                                                    Color(0xFF16803C)

                                                "CERRADA" ->
                                                    Color(0xFF475569)

                                                else ->
                                                    Color(0xFF9A6700)
                                            },

                                            fontWeight =
                                                FontWeight.Medium,

                                            modifier = Modifier.padding(

                                                horizontal = 12.dp,

                                                vertical = 6.dp
                                            )
                                        )
                                    }

                                    // ===== INSTRUCCIONES =====

                                    act.instrucciones

                                        ?.takeIf {
                                            it.isNotBlank()
                                        }

                                        ?.let {

                                            Text(

                                                text = it,

                                                style = MaterialTheme
                                                    .typography
                                                    .bodyMedium
                                            )
                                        }

                                    // ===== MATERIAL ADJUNTO =====

                                    if (act.archivoNombre != null) {

                                        OutlinedButton(

                                            onClick = {

                                                val url =
                                                    "http://10.0.2.2:8080" +
                                                            "/api/actividades/" +
                                                            "${act.id}/archivo"

                                                val intent = Intent(

                                                    Intent.ACTION_VIEW,

                                                    Uri.parse(url)
                                                )

                                                try {

                                                    context.startActivity(
                                                        intent
                                                    )

                                                } catch (e: Exception) {

                                                    Toast.makeText(

                                                        context,

                                                        "No se pudo abrir " +
                                                                "el archivo.",

                                                        Toast.LENGTH_SHORT

                                                    ).show()
                                                }
                                            },

                                            modifier =
                                                Modifier.fillMaxWidth()

                                        ) {

                                            Icon(

                                                Icons.Filled.AttachFile,

                                                contentDescription = null
                                            )

                                            Spacer(

                                                Modifier.width(6.dp)
                                            )

                                            Text("Ver material adjunto")
                                        }
                                    }

                                    // ===== GESTIONAR PREGUNTAS =====

                                    if (
                                        esDocente &&
                                        act.estado != "CERRADA"
                                    ) {

                                        Button(

                                            onClick = {

                                                navController.navigate(

                                                    "preguntas/${act.id}"
                                                )
                                            },

                                            modifier =
                                                Modifier.fillMaxWidth()

                                        ) {

                                            Text("Gestionar preguntas")
                                        }
                                    }

                                    // ===== VER RESULTADOS =====

                                    if (
                                        (esDocente || esAsistente) &&
                                        act.estado in listOf(
                                            "DISPONIBLE",
                                            "CERRADA"
                                        )
                                    ) {

                                        Button(

                                            onClick = {

                                                navController.navigate(

                                                    "resultados_personal/" +
                                                            "${act.id}"
                                                )
                                            },

                                            modifier =
                                                Modifier.fillMaxWidth()

                                        ) {

                                            Text("Ver resultados")
                                        }
                                    }

                                    // ===== CERRAR ACTIVIDAD =====

                                    if (
                                        puedeCerrar &&
                                        act.estado == "DISPONIBLE"
                                    ) {

                                        OutlinedButton(

                                            onClick = {

                                                actividadSeleccionada =
                                                    act
                                            },

                                            modifier =
                                                Modifier.fillMaxWidth(),

                                            colors = ButtonDefaults
                                                .outlinedButtonColors(

                                                    contentColor =
                                                        MaterialTheme
                                                            .colorScheme
                                                            .error
                                                )

                                        ) {

                                            Text("Cerrar actividad")
                                        }
                                    }

                                    // ===== INFORMACIÓN DE CIERRE =====

                                    if (act.estado == "CERRADA") {

                                        HorizontalDivider()

                                        Text(

                                            text =
                                                "Esta actividad ya no " +
                                                        "acepta respuestas. " +
                                                        "Los resultados anteriores " +
                                                        "se mantienen guardados.",

                                            style = MaterialTheme
                                                .typography.bodySmall,

                                            color = MaterialTheme
                                                .colorScheme
                                                .onSurfaceVariant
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
}