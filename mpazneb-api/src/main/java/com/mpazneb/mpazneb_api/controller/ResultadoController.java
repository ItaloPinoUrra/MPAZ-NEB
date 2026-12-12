package com.mpazneb.mpazneb_api.controller;


import com.mpazneb.mpazneb_api.entity.*;
import com.mpazneb.mpazneb_api.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/resultados")
public class ResultadoController {

    private final ResultadoActividadRepository resultadoRepository;
    private final RespuestaEstudianteRepository respuestaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ActividadRepository actividadRepository;
    private final PreguntaRepository preguntaRepository;

    public ResultadoController(
            ResultadoActividadRepository resultadoRepository,
            RespuestaEstudianteRepository respuestaRepository,
            UsuarioRepository usuarioRepository,
            ActividadRepository actividadRepository,
            PreguntaRepository preguntaRepository
    ) {
        this.resultadoRepository = resultadoRepository;
        this.respuestaRepository = respuestaRepository;
        this.usuarioRepository = usuarioRepository;
        this.actividadRepository = actividadRepository;
        this.preguntaRepository = preguntaRepository;
    }

    // ===== DATOS RECIBIDOS DESDE ANDROID =====

    public record RespuestaRequest(
            Long preguntaId,
            String respuesta
    ) {}

    public record EntregaRequest(
            Long usuarioId,
            Long actividadId,
            List<RespuestaRequest> respuestas
    ) {}

    // ===== DATOS DEVUELTOS A ANDROID =====

    public record ResultadoResponse(
            Long id,
            Long actividadId,
            String actividadNombre,
            Long usuarioId,
            String estudiante,
            LocalDateTime fecha,
            Integer puntajeObtenido,
            Integer puntajeMaximo,
            String estado
    ) {}

    // ===== ENTREGAR ACTIVIDAD =====

    @PostMapping("/entregar")
    @Transactional
    public ResponseEntity<ResultadoResponse> entregar(
            @RequestBody EntregaRequest request
    ) {

        if (request.usuarioId() == null
                || request.actividadId() == null
                || request.respuestas() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Datos incompletos"
            );
        }

        Usuario usuario = usuarioRepository
                .findById(request.usuarioId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Estudiante no encontrado"
                        )
                );

        Actividad actividad = actividadRepository
                .findById(request.actividadId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Actividad no encontrada"
                        )
                );

        // Validar estudiante

        if (!"ESTUDIANTE".equals(usuario.getRol())
                || !"ACTIVO".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuario no autorizado"
            );
        }

        // Validar estado de la actividad

        if (!"DISPONIBLE".equals(actividad.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La actividad ya no está disponible"
            );
        }

        // Validar curso

        if (usuario.getCurso() == null
                || !Objects.equals(
                usuario.getCurso(),
                actividad.getCurso()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La actividad no corresponde a tu curso"
            );
        }

        // Validar sección

        String seccionActividad = actividad.getSeccion();
        String seccionUsuario = usuario.getSeccion();

        if (seccionUsuario == null
                || seccionUsuario.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "El estudiante no tiene sección asignada"
            );
        }

        if (seccionActividad != null
                && !seccionActividad.isBlank()
                && !seccionActividad.trim().equalsIgnoreCase(
                seccionUsuario.trim()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La actividad no corresponde a tu sección"
            );
        }

        // Evitar entregas duplicadas

        if (resultadoRepository
                .existsByUsuario_IdAndActividad_Id(
                        usuario.getId(),
                        actividad.getId()
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya realizaste esta actividad"
            );
        }

        // Obtener preguntas desde la base de datos

        List<Pregunta> preguntas = preguntaRepository
                .findByActividad_IdOrderByOrdenAsc(
                        actividad.getId()
                );

        if (preguntas.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La actividad no tiene preguntas"
            );
        }

        // Organizar respuestas recibidas

        Map<Long, String> respuestasRecibidas =
                new HashMap<>();

        for (RespuestaRequest respuesta : request.respuestas()) {

            if (respuesta == null
                    || respuesta.preguntaId() == null
                    || respuesta.respuesta() == null
                    || respuesta.respuesta().isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Existen respuestas incompletas"
                );
            }

            if (respuestasRecibidas.containsKey(
                    respuesta.preguntaId()
            )) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Existen respuestas duplicadas"
                );
            }

            respuestasRecibidas.put(
                    respuesta.preguntaId(),
                    respuesta.respuesta().trim()
            );
        }

        // Validar preguntas pertenecientes a la actividad

        Set<Long> preguntasValidas = new HashSet<>();

        for (Pregunta pregunta : preguntas) {
            preguntasValidas.add(pregunta.getId());
        }

        if (!preguntasValidas.equals(
                respuestasRecibidas.keySet()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debes responder todas las preguntas de la actividad"
            );
        }

        // Crear resultado general

        ResultadoActividad resultado =
                new ResultadoActividad();

        resultado.setUsuario(usuario);
        resultado.setActividad(actividad);
        resultado.setFecha(LocalDateTime.now());
        resultado.setPuntajeObtenido(0);
        resultado.setPuntajeMaximo(preguntas.size());
        resultado.setEstado("PENDIENTE");

        resultado = resultadoRepository.save(resultado);

        int puntajeTotal = 0;

        boolean revisionPendiente = false;

        List<RespuestaEstudiante> respuestasGuardadas =
                new ArrayList<>();

        // Evaluar cada pregunta

        for (Pregunta pregunta : preguntas) {

            String respuestaUsuario =
                    respuestasRecibidas.get(pregunta.getId());

            RespuestaEstudiante respuesta =
                    new RespuestaEstudiante();

            respuesta.setResultado(resultado);
            respuesta.setPreguntaId(pregunta.getId());
            respuesta.setEnunciado(pregunta.getEnunciado());
            respuesta.setTipo(pregunta.getTipo());
            respuesta.setRespuesta(respuestaUsuario);
            respuesta.setRespuestaCorrecta(
                    pregunta.getRespuestaCorrecta()
            );
            respuesta.setPuntajeMaximo(1);

            // Corrección automática de alternativas

            if ("ALTERNATIVA".equals(pregunta.getTipo())) {

                String alternativas = pregunta.getAlternativas();

                if (alternativas == null
                        || alternativas.isBlank()
                        || pregunta.getRespuestaCorrecta() == null
                        || pregunta.getRespuestaCorrecta().isBlank()) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Existe una pregunta mal configurada"
                    );
                }

                List<String> opciones = Arrays.stream(
                                alternativas.split("\\|")
                        )
                        .map(String::trim)
                        .filter(opcion -> !opcion.isEmpty())
                        .toList();

                boolean respuestaValida = opciones.stream()
                        .anyMatch(opcion ->
                                opcion.equalsIgnoreCase(
                                        respuestaUsuario
                                )
                        );

                boolean claveValida = opciones.stream()
                        .anyMatch(opcion ->
                                opcion.equalsIgnoreCase(
                                        pregunta.getRespuestaCorrecta().trim()
                                )
                        );

                if (!claveValida) {

                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "La respuesta correcta no está entre las alternativas"
                    );
                }

                if (!respuestaValida) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Alternativa no válida"
                    );
                }

                boolean correcta = respuestaUsuario
                        .equalsIgnoreCase(
                                pregunta.getRespuestaCorrecta().trim()
                        );

                respuesta.setCorrecta(correcta);
                respuesta.setPuntajeObtenido(correcta ? 1 : 0);
                respuesta.setRevisada(true);

                respuesta.setRetroalimentacion(
                        pregunta.getRetroalimentacion()
                );

                if (correcta) {
                    puntajeTotal++;
                }

                // Preguntas de desarrollo

            } else if ("DESARROLLO".equals(pregunta.getTipo())) {

                respuesta.setCorrecta(null);
                respuesta.setPuntajeObtenido(null);
                respuesta.setRevisada(false);

                respuesta.setRetroalimentacion(
                        "Pendiente de revisión docente"
                );

                revisionPendiente = true;

            } else {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Tipo de pregunta no válido"
                );
            }

            respuestasGuardadas.add(respuesta);
        }

        // Guardar respuestas individuales

        respuestaRepository.saveAll(respuestasGuardadas);

        // Actualizar resultado general

        resultado.setPuntajeObtenido(puntajeTotal);

        resultado.setEstado(
                revisionPendiente
                        ? "PENDIENTE"
                        : "EVALUADA"
        );

        resultado = resultadoRepository.save(resultado);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertirResultado(resultado));
    }

    // ===== HISTORIAL DEL ESTUDIANTE =====

    @GetMapping("/estudiante/{usuarioId}")
    @Transactional(readOnly = true)
    public List<ResultadoResponse> obtenerHistorial(
            @PathVariable Long usuarioId
    ) {

        validarEstudiante(usuarioId);

        return resultadoRepository
                .findByUsuario_IdOrderByFechaDesc(usuarioId)
                .stream()
                .map(this::convertirResultado)
                .toList();
    }

// ===== MODELOS DE DETALLE =====

    public record RespuestaDetalle(
            Long preguntaId,
            String enunciado,
            String tipo,
            String respuesta,
            String respuestaCorrecta,
            Boolean correcta,
            Integer puntajeObtenido,
            Integer puntajeMaximo,
            String retroalimentacion,
            Boolean revisada
    ) {}

    public record ResultadoDetalle(
            ResultadoResponse resultado,
            List<RespuestaDetalle> respuestas
    ) {}

// ===== DETALLE DEL RESULTADO =====

    @GetMapping("/{resultadoId}/detalle")
    @Transactional(readOnly = true)
    public ResultadoDetalle obtenerDetalle(
            @PathVariable Long resultadoId,
            @RequestParam Long usuarioId
    ) {

        validarEstudiante(usuarioId);

        ResultadoActividad resultado = resultadoRepository
                .findById(resultadoId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Resultado no encontrado"
                        )
                );

        if (!Objects.equals(
                resultado.getUsuario().getId(),
                usuarioId
        )) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puedes consultar este resultado"
            );
        }

        List<RespuestaDetalle> respuestas = respuestaRepository
                .findByResultado_IdOrderByIdAsc(resultadoId)
                .stream()
                .map(respuesta -> new RespuestaDetalle(

                        respuesta.getPreguntaId(),

                        respuesta.getEnunciado(),

                        respuesta.getTipo(),

                        respuesta.getRespuesta(),

                        Boolean.TRUE.equals(respuesta.getRevisada())
                                ? respuesta.getRespuestaCorrecta()
                                : null,

                        respuesta.getCorrecta(),

                        respuesta.getPuntajeObtenido(),

                        respuesta.getPuntajeMaximo(),

                        respuesta.getRetroalimentacion(),

                        respuesta.getRevisada()

                ))
                .toList();

        return new ResultadoDetalle(
                convertirResultado(resultado),
                respuestas
        );
    }

// ===== VALIDAR ESTUDIANTE =====

    private Usuario validarEstudiante(Long usuarioId) {

        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Estudiante no encontrado"
                        )
                );

        if (!"ESTUDIANTE".equals(usuario.getRol())
                || !"ACTIVO".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuario no autorizado"
            );
        }

        return usuario;
    }
// ===== RESULTADOS POR ACTIVIDAD =====

    @GetMapping("/actividad/{actividadId}")
    @Transactional(readOnly = true)
    public List<ResultadoResponse> obtenerResultadosActividad(
            @PathVariable Long actividadId,
            @RequestParam Long usuarioId
    ) {

        validarPersonalEducativo(usuarioId);

        actividadRepository.findById(actividadId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Actividad no encontrada"
                        )
                );

        return resultadoRepository
                .findByActividad_IdOrderByFechaDesc(actividadId)
                .stream()
                .map(this::convertirResultado)
                .toList();
    }

// ===== RESUMEN DE RESULTADOS =====

    public record ResumenActividad(
            Long actividadId,
            String actividadNombre,
            String estadoActividad,
            Integer totalEntregas,
            Integer evaluadas,
            Integer pendientes,
            Double promedioPorcentaje
    ) {}

// ===== OBTENER RESUMEN DE UNA ACTIVIDAD =====

    @GetMapping("/actividad/{actividadId}/resumen")
    @Transactional(readOnly = true)
    public ResumenActividad obtenerResumenActividad(
            @PathVariable Long actividadId,
            @RequestParam Long usuarioId
    ) {

        validarPersonalEducativo(usuarioId);

        Actividad actividad = actividadRepository
                .findById(actividadId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Actividad no encontrada"
                        )
                );

        List<ResultadoActividad> resultados =
                resultadoRepository
                        .findByActividad_IdOrderByFechaDesc(
                                actividadId
                        );

        int evaluadas = (int) resultados.stream()
                .filter(resultado ->
                        "EVALUADA".equals(resultado.getEstado())
                )
                .count();

        int pendientes = (int) resultados.stream()
                .filter(resultado ->
                        "PENDIENTE".equals(resultado.getEstado())
                )
                .count();

        OptionalDouble promedio = resultados.stream()

                .filter(resultado ->
                        "EVALUADA".equals(resultado.getEstado())
                )

                .filter(resultado ->
                        resultado.getPuntajeMaximo() != null &&
                                resultado.getPuntajeMaximo() > 0
                )

                .mapToDouble(resultado ->

                        resultado.getPuntajeObtenido() * 100.0 /
                                resultado.getPuntajeMaximo()
                )

                .average();

        Double promedioPorcentaje = promedio.isPresent()
                ? Math.round(promedio.getAsDouble() * 100.0) / 100.0
                : null;

        return new ResumenActividad(

                actividad.getId(),

                actividad.getNombre(),

                actividad.getEstado(),

                resultados.size(),

                evaluadas,

                pendientes,

                promedioPorcentaje
        );
    }

// ===== DETALLE PARA DOCENTE Y ASISTENTE =====

    @GetMapping("/{resultadoId}/detalle-personal")
    @Transactional(readOnly = true)
    public ResultadoDetalle obtenerDetallePersonal(
            @PathVariable Long resultadoId,
            @RequestParam Long usuarioId
    ) {

        validarPersonalEducativo(usuarioId);

        ResultadoActividad resultado = resultadoRepository
                .findById(resultadoId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Resultado no encontrado"
                        )
                );

        List<RespuestaDetalle> respuestas = respuestaRepository
                .findByResultado_IdOrderByIdAsc(resultadoId)
                .stream()
                .map(respuesta -> new RespuestaDetalle(

                        respuesta.getPreguntaId(),

                        respuesta.getEnunciado(),

                        respuesta.getTipo(),

                        respuesta.getRespuesta(),

                        respuesta.getRespuestaCorrecta(),

                        respuesta.getCorrecta(),

                        respuesta.getPuntajeObtenido(),

                        respuesta.getPuntajeMaximo(),

                        respuesta.getRetroalimentacion(),

                        respuesta.getRevisada()

                ))
                .toList();

        return new ResultadoDetalle(

                convertirResultado(resultado),

                respuestas
        );
    }

// ===== VALIDAR PERSONAL EDUCATIVO =====

    private Usuario validarPersonalEducativo(Long usuarioId) {

        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Usuario no encontrado"
                        )
                );

        boolean rolPermitido =
                "DOCENTE".equals(usuario.getRol()) ||
                        "ASISTENTE".equals(usuario.getRol());

        if (!rolPermitido ||
                !"ACTIVO".equals(usuario.getEstado())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuario no autorizado para consultar resultados"
            );
        }

        return usuario;
    }
    // ===== CONVERTIR ENTIDAD A RESPUESTA SEGURA =====

    private ResultadoResponse convertirResultado(
            ResultadoActividad resultado
    ) {

        return new ResultadoResponse(
                resultado.getId(),
                resultado.getActividad().getId(),
                resultado.getActividad().getNombre(),
                resultado.getUsuario().getId(),
                resultado.getUsuario().getAlias(),
                resultado.getFecha(),
                resultado.getPuntajeObtenido(),
                resultado.getPuntajeMaximo(),
                resultado.getEstado()
        );
    }
}