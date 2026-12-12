package com.example.mpaz_neb.repository

import com.example.mpaz_neb.data.model.ResultadoResponse
import com.example.mpaz_neb.data.model.ResultadoDetalle
import com.example.mpaz_neb.data.model.ResumenActividad
import com.example.mpaz_neb.data.model.EvaluacionRequest
import com.example.mpaz_neb.data.model.EvaluacionResponse

import com.example.mpaz_neb.data.remote.MpazNebInstance

open class ResultadoRepository {

    // ===== RESULTADOS DE ACTIVIDAD =====

    open suspend fun obtenerResultados(

        actividadId: Long,

        usuarioId: Long

    ): List<ResultadoResponse> {

        return MpazNebInstance.api.getResultadosActividad(

            actividadId,

            usuarioId
        )
    }

    // ===== RESUMEN DE ACTIVIDAD =====

    open suspend fun obtenerResumen(

        actividadId: Long,

        usuarioId: Long

    ): ResumenActividad {

        return MpazNebInstance.api.getResumenActividad(

            actividadId,

            usuarioId
        )
    }

    // ===== DETALLE DE RESULTADO =====

    open suspend fun obtenerDetalle(

        resultadoId: Long,

        usuarioId: Long

    ): ResultadoDetalle {

        return MpazNebInstance.api.getDetallePersonal(

            resultadoId,

            usuarioId
        )
    }

    // ===== EVALUACIÓN MANUAL =====

    open suspend fun evaluarRespuesta(

        resultadoId: Long,

        preguntaId: Long,

        docenteId: Long,

        puntaje: Int,

        retroalimentacion: String

    ): EvaluacionResponse {

        val request = EvaluacionRequest(

            docenteId = docenteId,

            puntaje = puntaje,

            retroalimentacion = retroalimentacion
        )

        return MpazNebInstance.api.evaluarRespuesta(

            resultadoId = resultadoId,

            preguntaId = preguntaId,

            request = request
        )
    }
}