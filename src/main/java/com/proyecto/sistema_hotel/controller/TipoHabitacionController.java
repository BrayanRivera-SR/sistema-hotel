package com.proyecto.sistema_hotel.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionRequest;
import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionResponse;
import com.proyecto.sistema_hotel.service.TipoHabitacionService;

import java.util.List;

@RestController
@RequestMapping("/tipos-habitacion")
public class TipoHabitacionController {

    private final TipoHabitacionService service;

    public TipoHabitacionController(TipoHabitacionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TipoHabitacionResponse> crear(@RequestBody TipoHabitacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<TipoHabitacionResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoHabitacionResponse> actualizar(
            @PathVariable Long id,
            @RequestBody TipoHabitacionRequest request) {

        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}