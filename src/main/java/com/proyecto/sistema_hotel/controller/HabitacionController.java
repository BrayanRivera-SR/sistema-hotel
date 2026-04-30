package com.proyecto.sistema_hotel.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionRequest;
import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionResponse;
import com.proyecto.sistema_hotel.dto.Reserva.HistorialReservaResponse;
import com.proyecto.sistema_hotel.service.HabitacionService;

@RestController
@RequestMapping("/habitaciones")
public class HabitacionController {

    private final HabitacionService service;

    public HabitacionController(HabitacionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HabitacionResponse> crear(@RequestBody HabitacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<HabitacionResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<HabitacionResponse> actualizar(
            @PathVariable Long id,
            @RequestBody HabitacionRequest request) {

        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<HabitacionResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado) {

        return ResponseEntity.ok(service.cambiarEstado(id, estado));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<HabitacionResponse>> obtenerDisponibles(
            @RequestParam String fecha_inicio,
            @RequestParam String fecha_fin) {

        return ResponseEntity.ok(
                service.obtenerDisponibles(fecha_inicio, fecha_fin));
    }

    @GetMapping("/filtro")
    public ResponseEntity<List<HabitacionResponse>> filtrar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Long tipoId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax) {

        return ResponseEntity.ok(
                service.filtrar(estado, tipoId, precioMin, precioMax));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialReservaResponse>> historial(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.obtenerHistorial(id));
    }
}