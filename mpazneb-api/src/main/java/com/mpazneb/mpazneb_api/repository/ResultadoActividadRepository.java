package com.mpazneb.mpazneb_api.repository;

import com.mpazneb.mpazneb_api.entity.ResultadoActividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoActividadRepository
        extends JpaRepository<ResultadoActividad, Long> {

    List<ResultadoActividad>
    findByUsuario_IdOrderByFechaDesc(Long usuarioId);

    List<ResultadoActividad>
    findByActividad_IdOrderByFechaDesc(Long actividadId);

    Optional<ResultadoActividad>
    findByUsuario_IdAndActividad_Id(
            Long usuarioId,
            Long actividadId
    );

    boolean existsByUsuario_IdAndActividad_Id(
            Long usuarioId,
            Long actividadId
    );
}