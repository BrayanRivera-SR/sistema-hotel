package com.proyecto.sistema_hotel.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.proyecto.sistema_hotel.dto.Usuario.ResetPasswordRequest;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioRequest;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioResponse;
import com.proyecto.sistema_hotel.service.UsuarioService;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // =========================
    // RF01 - REGISTRAR USUARIO
    // =========================
    @PostMapping
    public ResponseEntity<Void> crearUsuario(@RequestBody UsuarioRequest request) {
        // Adaptado: llamamos a registrar() que devuelve void
        usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponse> actualizarUsuario(@PathVariable Long id,
            @RequestBody UsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.actualizarUsuario(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(@PathVariable Long id) {
        usuarioService.eliminarUsuario(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarUsuarios() {
        return ResponseEntity.ok(usuarioService.listarUsuarios());
    }

    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> asignarRol(@PathVariable Long id, @RequestParam String rol) {
        return ResponseEntity.ok(usuarioService.asignarRol(id, rol));
    }

    // =========================
    // BUSCAR POR EMAIL
    // =========================
    @GetMapping("/email/{email}")
    public ResponseEntity<UsuarioResponse> obtenerPorEmail(@PathVariable String email) {
        // Adaptado: llamamos al método exacto del service
        return ResponseEntity.ok(usuarioService.obtenerPorEmail(email));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(
            @PathVariable Long id,
            @RequestParam boolean activo) {

        return ResponseEntity.ok(usuarioService.cambiarEstado(id, activo));
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> resetearPassword(
            @PathVariable Long id,
            @RequestBody ResetPasswordRequest request) {

        usuarioService.resetearPassword(id, request.getNuevaContrasena());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtenerPorId(id));
    }
}