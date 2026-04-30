package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.Cliente.CrearClienteRequest;
import com.proyecto.sistema_hotel.dto.Cliente.ClienteResponse;
import com.proyecto.sistema_hotel.entity.ClienteEntity;

@Component
public class ClienteMapper {

    public ClienteEntity toEntity(CrearClienteRequest dto) {
        ClienteEntity entity = new ClienteEntity();
        entity.setNombre(dto.getNombre());
        entity.setApellido(dto.getApellido());
        entity.setCorreo(dto.getCorreo());
        entity.setTelefono(dto.getTelefono());
        entity.setDocumento(dto.getDocumento());
        return entity;
    }

    public ClienteResponse toResponse(ClienteEntity entity) {
        ClienteResponse dto = new ClienteResponse();
        dto.setId(entity.getIdCliente());
        dto.setNombre(entity.getNombre());
        dto.setApellido(entity.getApellido());
        dto.setCorreo(entity.getCorreo());
        dto.setTelefono(entity.getTelefono());
        dto.setDocumento(entity.getDocumento());
        return dto;
    }
}