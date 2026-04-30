package com.proyecto.sistema_hotel.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.sistema_hotel.dto.Reportes.IngresoResponse;
import com.proyecto.sistema_hotel.dto.Reportes.OcupacionResponse;
import com.proyecto.sistema_hotel.dto.Reportes.ReservaPorFechaResponse;
import com.proyecto.sistema_hotel.repository.ReportRepository;
import java.time.LocalDate;

@Service
public class ReportService {

    private final ReportRepository repository;

    public ReportService(ReportRepository repository) {
        this.repository = repository;
    }

    // OCUPACIÓN
    public OcupacionResponse obtenerOcupacion() {

        Long ocupadas = repository.contarReservasActivas();
        Long total = repository.totalHabitaciones();

        double porcentaje = (total == 0) ? 0 : (ocupadas * 100.0 / total);

        return new OcupacionResponse(ocupadas, total, porcentaje);
    }

    // INGRESOS
    public IngresoResponse obtenerIngresos(String inicio, String fin) {

        LocalDate fechaInicio = LocalDate.parse(inicio);
        LocalDate fechaFin = LocalDate.parse(fin);

        Double total = repository.totalIngresosPorFechas(fechaInicio, fechaFin);

        return new IngresoResponse(total != null ? total : 0.0);
    }

    // RESERVAS POR FECHA
    public List<ReservaPorFechaResponse> obtenerReservasPorFecha() {

        return repository.reservasPorFecha()
                .stream()
                .map(obj -> new ReservaPorFechaResponse((LocalDate) obj[0], (Long) obj[1]))
                .toList();
    }
}