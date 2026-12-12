package com.mpazneb.mpazneb_api.repository;

import com.mpazneb.mpazneb_api.entity.RespuestaEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RespuestaEstudianteRepository
        extends JpaRepository<RespuestaEstudiante, Long> {

    List<RespuestaEstudiante>
    findByResultado_IdOrderByIdAsc(Long resultadoId);
}