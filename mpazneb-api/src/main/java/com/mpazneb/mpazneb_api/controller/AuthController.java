
package com.mpazneb.mpazneb_api.controller;

import com.mpazneb.mpazneb_api.entity.Usuario;
import com.mpazneb.mpazneb_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // =========================
    // INICIO DE SESIÓN
    // =========================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> body
    ) {

        String alias = body.get("alias");
        String clave = body.get("clave");

        if (alias == null || clave == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Alias y clave son obligatorios")
            );
        }

        Optional<Usuario> usuarioOpt =
                usuarioRepository.findByAlias(alias.trim());

        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.status(401).body(
                    Map.of("error", "Credenciales incorrectas")
            );
        }

        Usuario usuario = usuarioOpt.get();

        String hashIngresado = sha256(clave);

        if (!usuario.getClave().equals(hashIngresado)) {
            return ResponseEntity.status(401).body(
                    Map.of("error", "Credenciales incorrectas")
            );
        }

        if (!"ACTIVO".equals(usuario.getEstado())) {
            return ResponseEntity.status(403).body(
                    Map.of("error", "Cuenta inactiva")
            );
        }

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("id", usuario.getId());
        respuesta.put("alias", usuario.getAlias());
        respuesta.put("rol", usuario.getRol());

        // Nuevos datos del estudiante
        respuesta.put("curso", usuario.getCurso());
        respuesta.put("seccion", usuario.getSeccion());

        respuesta.put(
                "token",
                "token-" + usuario.getId()
                        + "-" + System.currentTimeMillis()
        );

        return ResponseEntity.ok(respuesta);
    }

    // =========================
    // REGISTRO DE USUARIOS
    // =========================

    @PostMapping("/registro")
    public ResponseEntity<?> registro(
            @RequestBody Map<String, String> body
    ) {

        String alias = body.get("alias");
        String clave = body.get("clave");
        String rol = body.get("rol");

        String cursoTexto = body.get("curso");
        String seccion = body.get("seccion");

        if (alias == null || alias.trim().isEmpty()
                || clave == null || clave.trim().isEmpty()) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "Alias y clave son obligatorios")
            );
        }

        if (usuarioRepository.findByAlias(alias.trim()).isPresent()) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "El alias ya se encuentra registrado")
            );
        }

        // Validación de los cuatro roles

        String rolFinal =
                rol != null && !rol.isBlank()
                        ? rol.trim().toUpperCase(Locale.ROOT)
                        : "ESTUDIANTE";

        Set<String> rolesPermitidos = Set.of(
                "ADMIN",
                "DOCENTE",
                "ASISTENTE",
                "ESTUDIANTE"
        );

        if (!rolesPermitidos.contains(rolFinal)) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", "Rol de usuario no válido")
            );
        }

        Integer curso = null;

        // Validación exclusiva para estudiantes

        if ("ESTUDIANTE".equals(rolFinal)) {

            if (cursoTexto == null || cursoTexto.isBlank()) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "El curso es obligatorio")
                );
            }

            try {

                curso = Integer.parseInt(cursoTexto.trim());

            } catch (NumberFormatException e) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "El curso debe ser numérico")
                );
            }

            if (curso < 1 || curso > 4) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "El curso debe estar entre 1 y 4")
                );
            }

            if (seccion == null || seccion.isBlank()) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "La sección es obligatoria")
                );
            }

            seccion = seccion.trim().toUpperCase(Locale.ROOT);

            if (!seccion.matches("[A-Z]")) {

                return ResponseEntity.badRequest().body(
                        Map.of("error", "La sección debe ser una letra")
                );
            }

        } else {

            curso = null;
            seccion = null;
        }

        // Crear usuario

        Usuario nuevoUsuario = new Usuario(
                alias.trim(),
                sha256(clave),
                rolFinal,
                curso,
                seccion
        );

        usuarioRepository.save(nuevoUsuario);

        // Respuesta del servidor

        Map<String, Object> respuesta = new HashMap<>();

        respuesta.put("mensaje", "Usuario registrado exitosamente");
        respuesta.put("id", nuevoUsuario.getId());
        respuesta.put("alias", nuevoUsuario.getAlias());
        respuesta.put("rol", nuevoUsuario.getRol());
        respuesta.put("curso", nuevoUsuario.getCurso());
        respuesta.put("seccion", nuevoUsuario.getSeccion());

        return ResponseEntity.status(201).body(respuesta);
    }

    // =========================
    // HASH DE CONTRASEÑA
    // =========================

    private String sha256(String input) {

        try {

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

        } catch (Exception e) {

            throw new RuntimeException("Error hasheando", e);
        }
    }
}
