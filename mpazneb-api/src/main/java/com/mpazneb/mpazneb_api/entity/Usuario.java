
package com.mpazneb.mpazneb_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String alias;

    @NotBlank
    private String clave;

    @NotBlank
    private String rol;

    private String estado = "ACTIVO";

    // Curso del estudiante: 1° a 4° Básico
    @Min(1)
    @Max(4)
    private Integer curso;

    // Sección del estudiante: A, B, C, etc.
    private String seccion;

    @Column(length = 255)
    private String fotoPerfil;

    public Usuario() {}

    // Constructor original
    public Usuario(String alias, String clave, String rol) {
        this.alias = alias;
        this.clave = clave;
        this.rol = rol;
        this.estado = "ACTIVO";
    }

    // Constructor con curso y sección
    public Usuario(
            String alias,
            String clave,
            String rol,
            Integer curso,
            String seccion
    ) {
        this(alias, clave, rol);
        this.curso = curso;
        setSeccion(seccion);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getCurso() {
        return curso;
    }

    public void setCurso(Integer curso) {
        this.curso = curso;
    }

    public String getSeccion() {
        return seccion;
    }

    public void setSeccion(String seccion) {
        this.seccion = seccion == null || seccion.isBlank()
                ? null
                : seccion.trim().toUpperCase(
                java.util.Locale.ROOT
        );
    }
    // ===== FOTOGRAFÍA DE PERFIL =====

    public String getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }
}
