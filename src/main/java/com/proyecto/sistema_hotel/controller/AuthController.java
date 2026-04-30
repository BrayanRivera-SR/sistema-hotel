package com.proyecto.sistema_hotel.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.proyecto.sistema_hotel.dto.Login.LoginRequest;
import com.proyecto.sistema_hotel.dto.Login.LoginResponse;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioRequest;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioResponse;
import com.proyecto.sistema_hotel.entity.UsuarioEntity;
import com.proyecto.sistema_hotel.security.JwtProvider;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtProvider jwtProvider;
    private final com.proyecto.sistema_hotel.service.UsuarioService usuarioService;

    public AuthController(AuthenticationManager authManager,
            JwtProvider jwtProvider,
            com.proyecto.sistema_hotel.service.UsuarioService usuarioService) {
        this.authManager = authManager;
        this.jwtProvider = jwtProvider;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        // 1. Autenticación con Spring Security
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        // 2. Generar el Token
        String token = jwtProvider.generarToken(request.getEmail());

        // 3. Obtener los datos del usuario (Ahora devuelve UsuarioResponse)
        UsuarioResponse usuarioDto = usuarioService.obtenerPorEmail(request.getEmail());

        // 4. Construir respuesta
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setEmail(request.getEmail());
        response.setRol(usuarioDto.getRol()); // El DTO ya tiene el rol como String

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UsuarioRequest request) {
        // Adaptado para usar UsuarioRequest que es lo que el Service espera
        usuarioService.registrar(request);
        return ResponseEntity.ok("Usuario registrado exitosamente");
    }
}