package com.proyecto.sistema_hotel.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.proyecto.sistema_hotel.entity.HabitacionEntity;
import com.proyecto.sistema_hotel.enums.EstadoHabitacion;

@Repository
public interface HabitacionRepository extends JpaRepository<HabitacionEntity, Long> {
    long countByEstado(EstadoHabitacion estado);

    @Query("""
                SELECT COUNT(h)
                FROM HabitacionEntity h
                WHERE h.estado = 'DISPONIBLE'
                AND h.idHabitacion NOT IN (
                    SELECT r.habitacion.idHabitacion
                    FROM ReservaEntity r
                    WHERE r.estado = 'CONFIRMADA'
                    AND (
                        (r.fechaInicio <= :fin AND r.fechaFin >= :inicio)
                    )
                )
            """)
    long contarDisponiblesPorFechas(LocalDate inicio, LocalDate fin);

    @Query("""
                SELECT h
                FROM HabitacionEntity h
                WHERE h.estado = 'DISPONIBLE'
                AND h.idHabitacion NOT IN (
                    SELECT r.habitacion.idHabitacion
                    FROM ReservaEntity r
                    WHERE r.estado = 'CONFIRMADA'
                    AND (r.fechaInicio <= :fin AND r.fechaFin >= :inicio)
                )
            """)
    List<HabitacionEntity> buscarDisponibles(LocalDate inicio, LocalDate fin);

    @Query("""
                SELECT h FROM HabitacionEntity h
                WHERE (:estado IS NULL OR h.estado = :estado)
                AND (:tipoId IS NULL OR h.tipoHabitacion.idTipo = :tipoId)
                AND (:precioMin IS NULL OR h.precio >= :precioMin)
                AND (:precioMax IS NULL OR h.precio <= :precioMax)
            """)
    List<HabitacionEntity> filtrar(
            @Param("estado") EstadoHabitacion estado,
            @Param("tipoId") Long tipoId,
            @Param("precioMin") BigDecimal precioMin,
            @Param("precioMax") BigDecimal precioMax);
}