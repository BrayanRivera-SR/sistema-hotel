package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.Usuario.UsuarioRequest;
import com.proyecto.sistema_hotel.dto.Usuario.UsuarioResponse;
import com.proyecto.sistema_hotel.entity.UsuarioEntity;
import com.proyecto.sistema_hotel.enums.RolUsuario;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(UsuarioEntity entity) {
        if (entity == null)
            return null;

        UsuarioResponse response = new UsuarioResponse();
        response.setId(entity.getIdUsuario());
        response.setNombre(entity.getNombre());
        response.setEmail(entity.getEmail());
        // Manejo seguro de nulls en el Enum
        response.setRol(entity.getRol() != null ? entity.getRol().name() : null);

        return response;
    }

    public UsuarioEntity toEntity(UsuarioRequest request) {
        if (request == null)
            return null;

        UsuarioEntity entity = new UsuarioEntity();
        entity.setNombre(request.getNombre());
        entity.setEmail(request.getEmail());
        entity.setPassword(request.getPassword()); // Considera usar BCrypt aquí en el Service

        if (request.getRol() != null) {
            entity.setRol(mapRol(request.getRol()));
        }

        return entity;
    }

    public void updateEntity(UsuarioEntity entity, UsuarioRequest request) {
        if (request == null || entity == null)
            return;

        if (request.getNombre() != null)
            entity.setNombre(request.getNombre());
        if (request.getEmail() != null)
            entity.setEmail(request.getEmail());
        if (request.getPassword() != null)
            entity.setPassword(request.getPassword());

        if (request.getRol() != null) {
            entity.setRol(mapRol(request.getRol()));
        }
    }

    // MÉTODO AUXILIAR PARA EVITAR ERRORES DE ENUM
    private RolUsuario mapRol(String rolString) {
        try {
            return RolUsuario.valueOf(rolString.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            // Si el rol no existe, puedes asignar uno por defecto o lanzar una excepción
            // personalizada
            return RolUsuario.CLIENTE;
        }
    }
}