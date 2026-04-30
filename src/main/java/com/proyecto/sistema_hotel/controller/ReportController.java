package com.proyecto.sistema_hotel.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.sistema_hotel.dto.Reportes.IngresoResponse;
import com.proyecto.sistema_hotel.dto.Reportes.OcupacionResponse;
import com.proyecto.sistema_hotel.dto.Reportes.ReservaPorFechaResponse;
import com.proyecto.sistema_hotel.service.ReportService;

@RestController
@RequestMapping("/reportes")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/ocupacion")
    public ResponseEntity<OcupacionResponse> ocupacion() {
        return ResponseEntity.ok(service.obtenerOcupacion());
    }

    @GetMapping("/ingresos")
    public ResponseEntity<IngresoResponse> ingresos(
            @RequestParam String inicio,
            @RequestParam String fin) {

        return ResponseEntity.ok(service.obtenerIngresos(inicio, fin));
    }

    @GetMapping("/reservas-por-fecha")
    public ResponseEntity<List<ReservaPorFechaResponse>> reservasPorFecha() {
        return ResponseEntity.ok(service.obtenerReservasPorFecha());
    }
}
