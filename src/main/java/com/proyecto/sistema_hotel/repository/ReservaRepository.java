package com.proyecto.sistema_hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.proyecto.sistema_hotel.entity.HabitacionEntity;
import com.proyecto.sistema_hotel.entity.ReservaEntity;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<ReservaEntity, Long> {

    @Query("""
                SELECT COUNT(r) > 0
                FROM ReservaEntity r
                WHERE r.habitacion.idHabitacion = :idHabitacion
                AND r.estado <> com.proyecto.sistema_hotel.enums.EstadoReserva.CANCELADA
                AND (
                    :fechaInicio < r.fechaFin AND
                    :fechaFin > r.fechaInicio
                )
            """)
    boolean existeConflictoReserva(
            @Param("idHabitacion") Long idHabitacion,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin);

    @Query("""
                SELECT COUNT(r) > 0
                FROM ReservaEntity r
                WHERE r.habitacion.idHabitacion = :idHabitacion
                AND r.idReserva <> :idReserva
                AND r.estado <> com.proyecto.sistema_hotel.enums.EstadoReserva.CANCELADA
                AND (
                    :fechaInicio < r.fechaFin AND
                    :fechaFin > r.fechaInicio
                )
            """)
    boolean existeConflictoReservaModificacion(
            @Param("idHabitacion") Long idHabitacion,
            @Param("idReserva") Long idReserva,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin);

    @Query("""
                SELECT h FROM HabitacionEntity h
                WHERE h.idHabitacion NOT IN (
                    SELECT r.habitacion.idHabitacion
                    FROM ReservaEntity r
                    WHERE r.estado <> com.proyecto.sistema_hotel.enums.EstadoReserva.CANCELADA
                    AND (
                        :fechaInicio < r.fechaFin AND
                        :fechaFin > r.fechaInicio
                    )
                )
            """)
    List<HabitacionEntity> buscarDisponibles(
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin);

    List<ReservaEntity> findByClienteIdCliente(Long idCliente);

    @Query("""
                SELECT r FROM ReservaEntity r
                JOIN FETCH r.cliente
                WHERE r.habitacion.idHabitacion = :idHabitacion
                ORDER BY r.fechaInicio DESC
            """)
    List<ReservaEntity> obtenerHistorialPorHabitacion(Long idHabitacion);
}