package com.proyecto.sistema_hotel.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.sistema_hotel.dto.Usuario.UsuarioRequest;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioResponse;
import com.proyecto.sistema_hotel.entity.UsuarioEntity;
import com.proyecto.sistema_hotel.enums.RolUsuario;
import com.proyecto.sistema_hotel.mapper.UsuarioMapper;
import com.proyecto.sistema_hotel.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper mapper;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder,
            UsuarioMapper mapper) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    public void registrar(UsuarioRequest request) { // Usamos UsuarioRequest según tus DTOs
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }

        // Convertimos el DTO a Entidad usando el mapper
        UsuarioEntity usuario = mapper.toEntity(request);

        // Encriptar password
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));

        // VALIDACIÓN DE ROL (CLAVE)
        if (request.getRol() == null || request.getRol().isBlank()) {
            throw new RuntimeException("El rol es obligatorio");
        }

        RolUsuario rol;
        try {
            rol = RolUsuario.valueOf(request.getRol().toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Rol inválido. Valores permitidos: ADMIN, RECEPCIONISTA, CLIENTE");
        }

        usuario.setRol(rol);

        repository.save(usuario);
    }

    // =========================
    // RF02 - EDITAR USUARIO
    // =========================
    public UsuarioResponse actualizarUsuario(Long id, UsuarioRequest request) {
        UsuarioEntity usuarioExistente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));

        // Usamos el mapper para actualizar campos básicos (nombre, email, rol)
        mapper.updateEntity(usuarioExistente, request);

        // Si el request trae un password, lo encriptamos antes de guardar
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuarioExistente.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return mapper.toResponse(repository.save(usuarioExistente));
    }

    // =========================
    // RF03 - ELIMINAR USUARIO
    // =========================
    public void eliminarUsuario(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("No se puede eliminar: Usuario no encontrado");
        }
        repository.deleteById(id);
    }

    // =========================
    // LISTAR USUARIOS
    // =========================
    public List<UsuarioResponse> listarUsuarios() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    // =========================
    // RF04 - ASIGNAR ROLES
    // =========================
    public UsuarioResponse asignarRol(Long id, String rol) {
        UsuarioEntity usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        try {
            // Convertimos el String a Enum de forma segura
            usuario.setRol(RolUsuario.valueOf(rol.toUpperCase().trim()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(
                    "El rol '" + rol + "' no es válido. Roles permitidos: ADMIN, RECEPCIONISTA, CLIENTE");
        }

        return mapper.toResponse(repository.save(usuario));
    }

    public UsuarioResponse obtenerPorEmail(String email) {
        UsuarioEntity usuario = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Retornamos el DTO de respuesta en lugar de la entidad
        return mapper.toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo) {

        UsuarioEntity usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setActivo(activo);

        return mapper.toResponse(repository.save(usuario));
    }

    @Transactional
    public void resetearPassword(Long id, String nuevaPassword) {

        UsuarioEntity usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // IMPORTANTE: encriptar
        String passwordEncriptada = passwordEncoder.encode(nuevaPassword);

        usuario.setPassword(passwordEncriptada);

        repository.save(usuario);
    }

    public UsuarioResponse obtenerPorId(Long id) {

        UsuarioEntity usuario = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return mapper.toResponse(usuario);
    }
}
