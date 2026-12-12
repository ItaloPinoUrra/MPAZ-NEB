package com.example.mpaz_neb.data.model

// ===== RESPUESTA DEL ESTUDIANTE =====

data class RespuestaRequest(
    val preguntaId: Long,
    val respuesta: String
)

// ===== ENTREGA DE ACTIVIDAD =====

data class EntregaRequest(
    val usuarioId: Long,
    val actividadId: Long,
    val respuestas: List<RespuestaRequest>
)

// ===== RESULTADO GENERAL =====

data class ResultadoResponse(
    val id: Long,
    val actividadId: Long,
    val actividadNombre: String,
    val usuarioId: Long,
    val estudiante: String,
    val fecha: String,
    val puntajeObtenido: Int,
    val puntajeMaximo: Int,
    val estado: String
)

// ===== DETALLE DE RESPUESTA =====

data class RespuestaDetalle(
    val preguntaId: Long,
    val enunciado: String,
    val tipo: String,
    val respuesta: String,
    val respuestaCorrecta: String?,
    val correcta: Boolean?,
    val puntajeObtenido: Int?,
    val puntajeMaximo: Int,
    val retroalimentacion: String?,
    val revisada: Boolean
)

// ===== DETALLE DEL RESULTADO =====

data class ResultadoDetalle(
    val resultado: ResultadoResponse,
    val respuestas: List<RespuestaDetalle>
)

// ===== ESTADÍSTICAS DE ACTIVIDAD =====

data class ResumenActividad(
    val actividadId: Long,
    val actividadNombre: String,
    val estadoActividad: String,
    val totalEntregas: Int,
    val evaluadas: Int,
    val pendientes: Int,
    val promedioPorcentaje: Double?
)

// ===== SOLICITUD DE EVALUACIÓN DOCENTE =====

data class EvaluacionRequest(
    val docenteId: Long,
    val puntaje: Int,
    val retroalimentacion: String
)

// ===== RESPUESTA DE EVALUACIÓN DOCENTE =====

data class EvaluacionResponse(
    val resultadoId: Long,
    val preguntaId: Long,
    val puntajePregunta: Int,
    val puntajeObtenido: Int,
    val puntajeMaximo: Int,
    val estado: String,
    val correcta: Boolean,
    val revisada: Boolean,
    val retroalimentacion: String?,
    val mensaje: String
)