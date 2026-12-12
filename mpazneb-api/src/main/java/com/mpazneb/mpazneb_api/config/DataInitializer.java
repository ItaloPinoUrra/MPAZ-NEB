package com.mpazneb.mpazneb_api.config;

import com.mpazneb.mpazneb_api.entity.Usuario;
import com.mpazneb.mpazneb_api.entity.Actividad;
import com.mpazneb.mpazneb_api.entity.Pregunta;

import com.mpazneb.mpazneb_api.repository.UsuarioRepository;
import com.mpazneb.mpazneb_api.repository.ActividadRepository;
import com.mpazneb.mpazneb_api.repository.PreguntaRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private PreguntaRepository preguntaRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) throws Exception {

        // ===== USUARIOS ADMINISTRATIVOS =====

        crearUsuario("admin", "admin123", "ADMIN");

        crearUsuario("docente", "docente123", "DOCENTE");

        crearUsuario("asistente", "asist123", "ASISTENTE");

        // ===== ESTUDIANTES DE PRUEBA =====

        crearEstudiante("estudiante", "estu123", 1, "A");

        crearEstudiante("estudiante1b", "estu123", 1, "B");

        crearEstudiante("estudiante2a", "estu123", 2, "A");

        crearEstudiante("estudiante3a", "estu123", 3, "A");

        crearEstudiante("estudiante4a", "estu123", 4, "A");

        // ===== ACTIVIDAD DE DEMOSTRACIÓN =====

        crearActividadDemostracion();
    }

    // ===== CREAR USUARIOS =====

    private void crearUsuario(
            String alias,
            String clave,
            String rol
    ) throws Exception {

        if (usuarioRepository.findByAlias(alias).isEmpty()) {

            Usuario usuario = new Usuario(
                    alias,
                    sha256(clave),
                    rol
            );

            usuarioRepository.save(usuario);

            System.out.println(
                    "Usuario creado: " + alias + " (" + rol + ")"
            );
        }
    }

    // ===== CREAR ESTUDIANTES =====

    private void crearEstudiante(
            String alias,
            String clave,
            Integer curso,
            String seccion
    ) throws Exception {

        var existente = usuarioRepository.findByAlias(alias);

        if (existente.isPresent()) {

            Usuario estudiante = existente.get();

            if ("ESTUDIANTE".equals(estudiante.getRol())
                    && (estudiante.getCurso() == null
                    || estudiante.getSeccion() == null)) {

                estudiante.setCurso(curso);
                estudiante.setSeccion(seccion);

                usuarioRepository.save(estudiante);

                System.out.println(
                        "Estudiante actualizado: " + alias
                                + " - Curso: " + curso + seccion
                );
            }

        } else {

            Usuario estudiante = new Usuario(
                    alias,
                    sha256(clave),
                    "ESTUDIANTE",
                    curso,
                    seccion
            );

            usuarioRepository.save(estudiante);

            System.out.println(
                    "Estudiante creado: " + alias
                            + " - Curso: " + curso + seccion
            );
        }
    }

    // ===== CREAR ACTIVIDAD DE DEMOSTRACIÓN =====

    private void crearActividadDemostracion() {

        String nombre = "Sumas y restas básicas";

        boolean existe = actividadRepository
                .findAll()
                .stream()
                .anyMatch(actividad ->

                        nombre.equals(actividad.getNombre()) &&

                                "MATEMATICA".equals(actividad.getModulo()) &&

                                Objects.equals(actividad.getCurso(), 1) &&

                                "A".equalsIgnoreCase(actividad.getSeccion())
                );

        // Evitar actividades duplicadas

        if (existe) {

            System.out.println(
                    "La actividad de demostración ya existe."
            );

            return;
        }

        Actividad actividad = new Actividad();

        actividad.setNombre(nombre);

        actividad.setModulo("MATEMATICA");

        actividad.setCurso(1);

        actividad.setSeccion("A");

        actividad.setDificultad(1);

        actividad.setInstrucciones(
                "Resuelve las siguientes sumas y restas. " +
                        "Selecciona la alternativa correcta y responde " +
                        "la última pregunta con tus propias palabras."
        );

        actividad.setEstado("DISPONIBLE");

        actividad = actividadRepository.save(actividad);

        // ===== PREGUNTA 1 =====

        crearPregunta(
                actividad,
                "¿Cuánto es 2 + 3?",
                "ALTERNATIVA",
                "4|5|6",
                "5",
                "Al sumar 2 y 3 obtenemos 5.",
                1
        );

        // ===== PREGUNTA 2 =====

        crearPregunta(
                actividad,
                "¿Cuánto es 4 + 2?",
                "ALTERNATIVA",
                "5|6|7",
                "6",
                "Al sumar 4 y 2 obtenemos 6.",
                2
        );

        // ===== PREGUNTA 3 =====

        crearPregunta(
                actividad,
                "¿Cuánto es 8 - 3?",
                "ALTERNATIVA",
                "4|5|6",
                "5",
                "Si quitamos 3 elementos de 8, quedan 5.",
                3
        );

        // ===== PREGUNTA 4 =====

        crearPregunta(
                actividad,
                "¿Cuánto es 9 - 4?",
                "ALTERNATIVA",
                "5|6|7",
                "5",
                "Si restamos 4 a 9, obtenemos 5.",
                4
        );

        // ===== PREGUNTA 5 =====

        crearPregunta(
                actividad,
                "Explica cómo resolverías 3 + 4.",
                "DESARROLLO",
                null,
                "El estudiante debe explicar cómo suma " +
                        "3 y 4 para obtener 7.",
                "Explica el procedimiento utilizado " +
                        "para obtener el resultado.",
                5
        );

        System.out.println(
                "Actividad de demostración creada: " + nombre
        );

        System.out.println(
                "Curso asignado: 1° Básico A"
        );

        System.out.println(
                "Se crearon 5 preguntas de demostración."
        );
    }

    // ===== CREAR PREGUNTAS =====

    private void crearPregunta(
            Actividad actividad,
            String enunciado,
            String tipo,
            String alternativas,
            String respuestaCorrecta,
            String retroalimentacion,
            Integer orden
    ) {

        Pregunta pregunta = new Pregunta();

        pregunta.setActividad(actividad);

        pregunta.setEnunciado(enunciado);

        pregunta.setTipo(tipo);

        pregunta.setAlternativas(alternativas);

        pregunta.setRespuestaCorrecta(respuestaCorrecta);

        pregunta.setRetroalimentacion(retroalimentacion);

        pregunta.setOrden(orden);

        preguntaRepository.save(pregunta);
    }

    // ===== CIFRADO DE CONTRASEÑAS =====

    private String sha256(String input) throws Exception {

        MessageDigest md =
                MessageDigest.getInstance("SHA-256");

        byte[] hash = md.digest(
                input.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder sb = new StringBuilder();

        for (byte b : hash) {

            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }
}