package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionRequest;
import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionResponse;
import com.proyecto.sistema_hotel.entity.TipoHabitacionEntity;

@Component
public class TipoHabitacionMapper {

    public TipoHabitacionEntity toEntity(TipoHabitacionRequest request) {
        TipoHabitacionEntity entity = new TipoHabitacionEntity();

        entity.setNombre(request.getNombre());
        entity.setDescripcion(request.getDescripcion());
        entity.setCapacidad(request.getCapacidad());

        return entity;
    }

    public TipoHabitacionResponse toResponse(TipoHabitacionEntity entity) {
        TipoHabitacionResponse response = new TipoHabitacionResponse();

        response.setId(entity.getIdTipo());
        response.setNombre(entity.getNombre());
        response.setDescripcion(entity.getDescripcion());
        response.setCapacidad(entity.getCapacidad());

        return response;
    }
}
