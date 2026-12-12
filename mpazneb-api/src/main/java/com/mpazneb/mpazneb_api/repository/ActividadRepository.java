package com.mpazneb.mpazneb_api.repository;

import com.mpazneb.mpazneb_api.entity.Actividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActividadRepository
        extends JpaRepository<Actividad, Long> {

    @Query("""
        SELECT a FROM Actividad a
        WHERE a.curso = :curso
        AND (
            a.seccion IS NULL
            OR TRIM(a.seccion) = ''
            OR UPPER(TRIM(a.seccion)) = UPPER(:seccion)
        )
        AND a.estado = 'DISPONIBLE'
        AND a.modulo = :modulo
        ORDER BY a.id DESC
        """)
    List<Actividad> buscarActividadesAsignadas(
            @Param("curso") Integer curso,
            @Param("seccion") String seccion,
            @Param("modulo") String modulo
    );
}