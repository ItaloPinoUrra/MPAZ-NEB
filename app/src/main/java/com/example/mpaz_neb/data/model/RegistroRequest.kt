
package com.example.mpaz_neb.data.model

data class RegistroRequest(
    val alias: String,
    val clave: String,
    val rol: String,
    val curso: Int? = null,
    val seccion: String? = null
)

data class RegistroResponse(
    val mensaje: String,
    val id: Long? = null,
    val alias: String? = null,
    val rol: String? = null,
    val curso: Int? = null,
    val seccion: String? = null
)
