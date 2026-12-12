package com.example.mpaz_neb.model

data class UsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val rol: String = "ESTUDIANTE",
    val aceptaTerminos: Boolean = false,
    val imagenUri: String? = null,
    val errores: UsuarioErrores = UsuarioErrores()
)
