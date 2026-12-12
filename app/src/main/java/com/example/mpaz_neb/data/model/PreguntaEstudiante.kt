package com.example.mpaz_neb.data.model

data class PreguntaEstudiante(
    val id: Long,
    val enunciado: String,
    val tipo: String,
    val alternativas: String?,
    val orden: Int?
)