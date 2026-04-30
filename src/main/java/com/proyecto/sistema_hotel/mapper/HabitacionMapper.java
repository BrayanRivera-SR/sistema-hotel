package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionRequest;
import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionResponse;
import com.proyecto.sistema_hotel.entity.HabitacionEntity;
import com.proyecto.sistema_hotel.entity.TipoHabitacionEntity;
import com.proyecto.sistema_hotel.enums.EstadoHabitacion;

@Component
public class HabitacionMapper {

    public HabitacionEntity toEntity(HabitacionRequest request, TipoHabitacionEntity tipo) {
        HabitacionEntity entity = new HabitacionEntity();

        entity.setNumero(request.getNumero());
        entity.setPrecio(request.getPrecio());
        entity.setEstado(EstadoHabitacion.valueOf(request.getEstado()));
        entity.setTipoHabitacion(tipo);

        return entity;
    }

    public HabitacionResponse toResponse(HabitacionEntity entity) {
        HabitacionResponse response = new HabitacionResponse();

        response.setId(entity.getIdHabitacion());
        response.setNumero(entity.getNumero());
        response.setPrecio(entity.getPrecio());
        response.setEstado(entity.getEstado().name());

        response.setTipoHabitacionId(entity.getTipoHabitacion().getIdTipo());
        response.setTipoHabitacionNombre(entity.getTipoHabitacion().getNombre());

        return response;
    }
}
