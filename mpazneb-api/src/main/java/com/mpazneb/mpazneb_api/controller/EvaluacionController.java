package com.mpazneb.mpazneb_api.controller;

import com.mpazneb.mpazneb_api.entity.*;
import com.mpazneb.mpazneb_api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/evaluaciones")
public class EvaluacionController {

    private final UsuarioRepository usuarioRepository;

    private final ResultadoActividadRepository resultadoRepository;

    private final RespuestaEstudianteRepository respuestaRepository;

    public EvaluacionController(
            UsuarioRepository usuarioRepository,
            ResultadoActividadRepository resultadoRepository,
            RespuestaEstudianteRepository respuestaRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.resultadoRepository = resultadoRepository;
        this.respuestaRepository = respuestaRepository;
    }

    // ===== SOLICITUD DE EVALUACIÓN =====

    public record EvaluacionRequest(
            Long docenteId,
            Integer puntaje,
            String retroalimentacion
    ) {}

    // ===== RESPUESTA DE EVALUACIÓN =====

    public record EvaluacionResponse(
            Long resultadoId,
            Long preguntaId,
            Integer puntajePregunta,
            Integer puntajeObtenido,
            Integer puntajeMaximo,
            String estado,
            Boolean correcta,
            Boolean revisada,
            String retroalimentacion,
            String mensaje
    ) {}

    // ===== EVALUAR RESPUESTA =====

    @PutMapping("/{resultadoId}/preguntas/{preguntaId}")
    @Transactional
    public EvaluacionResponse evaluarRespuesta(

            @PathVariable Long resultadoId,

            @PathVariable Long preguntaId,

            @RequestBody EvaluacionRequest request

    ) {

        // ===== VALIDAR SOLICITUD =====

        if (request == null ||
                request.docenteId() == null ||
                request.puntaje() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes indicar el docente y el puntaje"
            );
        }

        // ===== VALIDAR DOCENTE =====

        validarDocente(request.docenteId());

        // ===== BUSCAR RESULTADO =====

        ResultadoActividad resultado =
                resultadoRepository.findById(resultadoId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Resultado no encontrado"
                                )
                        );

        // ===== OBTENER RESPUESTAS =====

        List<RespuestaEstudiante> respuestas =
                respuestaRepository
                        .findByResultado_IdOrderByIdAsc(
                                resultadoId
                        );

        // ===== BUSCAR PREGUNTA =====

        RespuestaEstudiante respuesta = respuestas
                .stream()
                .filter(r ->
                        Objects.equals(
                                r.getPreguntaId(),
                                preguntaId
                        )
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Respuesta no encontrada"
                        )
                );

        // ===== VALIDAR TIPO DE PREGUNTA =====

        if (!"DESARROLLO".equals(respuesta.getTipo())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se pueden evaluar manualmente " +
                            "las preguntas de desarrollo"
            );
        }

        // ===== VALIDAR PUNTAJE =====

        Integer puntajeMaximo =
                respuesta.getPuntajeMaximo();

        if (puntajeMaximo == null ||
                puntajeMaximo <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La pregunta no tiene un puntaje válido"
            );
        }

        Integer puntaje = request.puntaje();

        if (puntaje < 0 || puntaje > puntajeMaximo) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El puntaje debe estar entre 0 y " +
                            puntajeMaximo
            );
        }

        // ===== VALIDAR RETROALIMENTACIÓN =====

        String retroalimentacion =
                request.retroalimentacion() == null
                        ? ""
                        : request.retroalimentacion().trim();

        if (retroalimentacion.length() > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La retroalimentación no puede superar " +
                            "los 1000 caracteres"
            );
        }

        // ===== GUARDAR EVALUACIÓN =====

        respuesta.setPuntajeObtenido(puntaje);

        respuesta.setRevisada(true);

        respuesta.setCorrecta(
                puntaje.equals(puntajeMaximo)
        );

        respuesta.setRetroalimentacion(
                retroalimentacion.isBlank()
                        ? null
                        : retroalimentacion
        );

        respuestaRepository.save(respuesta);

        // ===== RECALCULAR PUNTAJE TOTAL =====

        int puntajeTotal = respuestas
                .stream()
                .mapToInt(r ->
                        r.getPuntajeObtenido() == null
                                ? 0
                                : r.getPuntajeObtenido()
                )
                .sum();

        int puntajeMaximoTotal = respuestas
                .stream()
                .mapToInt(r ->
                        r.getPuntajeMaximo() == null
                                ? 0
                                : r.getPuntajeMaximo()
                )
                .sum();

        // ===== VERIFICAR PREGUNTAS PENDIENTES =====

        boolean todasRevisadas = respuestas
                .stream()
                .allMatch(r ->
                        Boolean.TRUE.equals(
                                r.getRevisada()
                        )
                );

        // ===== ACTUALIZAR RESULTADO =====

        resultado.setPuntajeObtenido(
                puntajeTotal
        );

        resultado.setPuntajeMaximo(
                puntajeMaximoTotal
        );

        resultado.setEstado(
                todasRevisadas
                        ? "EVALUADA"
                        : "PENDIENTE"
        );

        resultadoRepository.save(resultado);

        // ===== DEVOLVER RESULTADO ACTUALIZADO =====

        return new EvaluacionResponse(

                resultado.getId(),

                respuesta.getPreguntaId(),

                respuesta.getPuntajeObtenido(),

                resultado.getPuntajeObtenido(),

                resultado.getPuntajeMaximo(),

                resultado.getEstado(),

                respuesta.getCorrecta(),

                respuesta.getRevisada(),

                respuesta.getRetroalimentacion(),

                "Evaluación guardada correctamente"
        );
    }

    // ===== VALIDAR PERMISOS DEL DOCENTE =====

    private Usuario validarDocente(Long docenteId) {

        Usuario usuario = usuarioRepository
                .findById(docenteId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Docente no encontrado"
                        )
                );

        if (!"DOCENTE".equals(usuario.getRol())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo los docentes pueden evaluar respuestas"
            );
        }

        if (!"ACTIVO".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta no se encuentra activa"
            );
        }

        return usuario;
    }
}