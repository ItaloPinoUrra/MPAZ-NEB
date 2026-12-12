package com.example.mpaz_neb.data.remote

import com.example.mpaz_neb.data.model.*

import okhttp3.MultipartBody

import retrofit2.http.*

interface MpazNebApi {

    // ==========================================
    // AUTENTICACIÓN
    // ==========================================

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("api/auth/registro")
    suspend fun registrar(
        @Body request: RegistroRequest
    ): RegistroResponse

    // ==========================================
    // ACTIVIDADES
    // ==========================================

    @GET("api/actividades")
    suspend fun getActividades(): List<Actividad>

    @GET("api/actividades/{id}")
    suspend fun getActividad(
        @Path("id") id: Long
    ): Actividad

    @POST("api/actividades")
    suspend fun crearActividad(
        @Body actividad: Actividad
    ): Actividad

    @PUT("api/actividades/{id}")
    suspend fun actualizarActividad(
        @Path("id") id: Long,
        @Body actividad: Actividad
    ): Actividad

    @DELETE("api/actividades/{id}")
    suspend fun eliminarActividad(
        @Path("id") id: Long
    )

    // ==========================================
    // ACTIVIDADES ASIGNADAS
    // ==========================================

    @GET("api/actividades/asignadas")
    suspend fun getActividadesAsignadas(

        @Query("usuarioId")
        usuarioId: Long,

        @Query("modulo")
        modulo: String

    ): List<Actividad>

    // ==========================================
    // CIERRE DE ACTIVIDADES
    // ==========================================

    @PUT("api/actividades/{id}/cerrar")
    suspend fun cerrarActividad(
        @Path("id") id: Long
    ): Actividad

    // ==========================================
    // ARCHIVOS ADJUNTOS
    // ==========================================

    @Multipart
    @POST("api/actividades/{id}/archivo")
    suspend fun subirArchivo(

        @Path("id")
        id: Long,

        @Part
        archivo: MultipartBody.Part

    ): Map<String, String>

    // ==========================================
    // PREGUNTAS
    // ==========================================

    @GET("api/actividades/{id}/preguntas")
    suspend fun getPreguntas(

        @Path("id")
        actividadId: Long

    ): List<Pregunta>

    @POST("api/actividades/{id}/preguntas")
    suspend fun crearPregunta(

        @Path("id")
        actividadId: Long,

        @Body
        pregunta: Pregunta

    ): Pregunta

    @PUT("api/preguntas/{id}")
    suspend fun actualizarPregunta(

        @Path("id")
        id: Long,

        @Body
        pregunta: Pregunta

    ): Pregunta

    @DELETE("api/preguntas/{id}")
    suspend fun eliminarPregunta(
        @Path("id") id: Long
    )

    // ==========================================
    // PREGUNTAS PARA ESTUDIANTES
    // ==========================================

    @GET("api/actividades/{id}/preguntas-estudiante")
    suspend fun getPreguntasEstudiante(

        @Path("id")
        actividadId: Long,

        @Query("usuarioId")
        usuarioId: Long

    ): List<PreguntaEstudiante>

    // ==========================================
    // ENTREGA DE ACTIVIDADES
    // ==========================================

    @POST("api/resultados/entregar")
    suspend fun entregarActividad(

        @Body
        request: EntregaRequest

    ): ResultadoResponse

    // ==========================================
    // HISTORIAL DEL ESTUDIANTE
    // ==========================================

    @GET("api/resultados/estudiante/{usuarioId}")
    suspend fun getHistorialEstudiante(

        @Path("usuarioId")
        usuarioId: Long

    ): List<ResultadoResponse>

    @GET("api/resultados/{resultadoId}/detalle")
    suspend fun getDetalleResultado(

        @Path("resultadoId")
        resultadoId: Long,

        @Query("usuarioId")
        usuarioId: Long

    ): ResultadoDetalle

    // ==========================================
    // RESULTADOS PARA DOCENTE Y ASISTENTE
    // ==========================================

    @GET("api/resultados/actividad/{actividadId}")
    suspend fun getResultadosActividad(

        @Path("actividadId")
        actividadId: Long,

        @Query("usuarioId")
        usuarioId: Long

    ): List<ResultadoResponse>

    @GET("api/resultados/actividad/{actividadId}/resumen")
    suspend fun getResumenActividad(

        @Path("actividadId")
        actividadId: Long,

        @Query("usuarioId")
        usuarioId: Long

    ): ResumenActividad

    @GET("api/resultados/{resultadoId}/detalle-personal")
    suspend fun getDetallePersonal(

        @Path("resultadoId")
        resultadoId: Long,

        @Query("usuarioId")
        usuarioId: Long

    ): ResultadoDetalle

    // ==========================================
    // EVALUACIÓN MANUAL DOCENTE
    // ==========================================

    @PUT("api/evaluaciones/{resultadoId}/preguntas/{preguntaId}")
    suspend fun evaluarRespuesta(

        @Path("resultadoId")
        resultadoId: Long,

        @Path("preguntaId")
        preguntaId: Long,

        @Body
        request: EvaluacionRequest

    ): EvaluacionResponse
}