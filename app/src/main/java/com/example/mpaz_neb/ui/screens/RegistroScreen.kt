package com.example.mpaz_neb.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_neb.viewmodels.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    navController: NavController,
    viewModel: RegistroViewModel,
    esRegistroAdmin: Boolean = false
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current
    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(
                Context.VIBRATOR_MANAGER_SERVICE
            ) as VibratorManager

            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(
                Context.VIBRATOR_SERVICE
            ) as Vibrator
        }
    }

    LaunchedEffect(estado.error) {
        if (estado.error != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        200,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(200L)
            }
        }
    }
    var menuExpandido by remember { mutableStateOf(false) }
    val rolesDisponibles = if (esRegistroAdmin) {
        listOf("ESTUDIANTE", "DOCENTE", "ASISTENTE", "ADMIN")
    } else {
        listOf("ESTUDIANTE")
    }
    var menuCurso by remember { mutableStateOf(false) }
    var menuSeccion by remember { mutableStateOf(false) }
    val cursosDisponibles = listOf(1, 2, 3, 4)
    val seccionesDisponibles = ('A'..'Z').map { it.toString() }

    LaunchedEffect(estado.registroExitoso) {
        if (estado.registroExitoso) {
            Toast.makeText(context, estado.mensajeExito ?: "Registro exitoso", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esRegistroAdmin) "Registrar usuario" else "Crear Cuenta") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Registro de Nuevo Usuario",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (esRegistroAdmin) "Crea una nueva cuenta del sistema"
                else "Completa los datos para crear tu cuenta en MPAZ NEB",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = estado.alias,
                onValueChange = viewModel::onAliasChange,
                label = { Text("Alias / Nombre de usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.clave,
                onValueChange = viewModel::onClaveChange,
                label = { Text("Contraseña (mín. 6 caracteres)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.confirmarClave,
                onValueChange = viewModel::onConfirmarClaveChange,
                label = { Text("Confirmar Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            // Selector de Rol
            ExposedDropdownMenuBox(
                expanded = menuExpandido,
                onExpandedChange = { menuExpandido = !menuExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = estado.rol,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rol de Usuario") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpandido) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = { menuExpandido = false }
                ) {
                    rolesDisponibles.forEach { rol ->
                        DropdownMenuItem(
                            text = { Text(rol) },
                            onClick = {
                                viewModel.onRolChange(rol)
                                menuExpandido = false
                            }
                        )
                    }
                }
            }

            if (estado.rol == "ESTUDIANTE") {
                ExposedDropdownMenuBox(
                    expanded = menuCurso,
                    onExpandedChange = { menuCurso = !menuCurso },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = estado.curso?.let { "${it}° Básico" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Curso") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCurso) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuCurso,
                        onDismissRequest = { menuCurso = false }
                    ) {
                        cursosDisponibles.forEach { curso ->
                            DropdownMenuItem(
                                text = { Text("${curso}° Básico") },
                                onClick = {
                                    viewModel.onCursoChange(curso)
                                    menuCurso = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = menuSeccion,
                    onExpandedChange = { menuSeccion = !menuSeccion },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = estado.seccion,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sección") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuSeccion) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuSeccion,
                        onDismissRequest = { menuSeccion = false }
                    ) {
                        seccionesDisponibles.forEach { seccion ->
                            DropdownMenuItem(
                                text = { Text(seccion) },
                                onClick = {
                                    viewModel.onSeccionChange(seccion)
                                    menuSeccion = false
                                }
                            )
                        }
                    }
                }
            }

            if (estado.error != null) {
                Text(
                    text = estado.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { viewModel.registrar() },
                enabled = !estado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Registrarse")
                }
            }
        }
    }
}
