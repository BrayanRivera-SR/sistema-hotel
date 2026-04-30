package com.proyecto.sistema_hotel.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.proyecto.sistema_hotel.entity.ReservaEntity;

@Repository
public interface ReportRepository extends JpaRepository<ReservaEntity, Long> {

    // 1. OCUPACIÓN
    @Query("""
                SELECT COUNT(r)
                FROM ReservaEntity r
                WHERE r.estado = com.proyecto.sistema_hotel.enums.EstadoReserva.CONFIRMADA
                AND CURRENT_DATE BETWEEN r.fechaInicio AND r.fechaFin
            """)
    Long contarReservasActivas();

    @Query("""
                SELECT COUNT(h)
                FROM HabitacionEntity h
            """)
    Long totalHabitaciones();

    // 2. INGRESOS
    @Query("""
                SELECT SUM(p.monto)
                FROM PagoEntity p
                WHERE p.estadoPago = com.proyecto.sistema_hotel.enums.EstadoPago.PAGADO
            """)
    Double totalIngresos();

    // 3. RESERVAS POR FECHA
    @Query("""
                SELECT r.fechaInicio, COUNT(r)
                FROM ReservaEntity r
                GROUP BY r.fechaInicio
            """)
    List<Object[]> reservasPorFecha();

    @Query("""
                SELECT SUM(r.costoTotal)
                FROM ReservaEntity r
                WHERE r.fechaInicio >= :inicio
                  AND r.fechaFin <= :fin
                  AND r.estado = 'CONFIRMADA'
            """)
    Double totalIngresosPorFechas(LocalDate inicio, LocalDate fin);
}
