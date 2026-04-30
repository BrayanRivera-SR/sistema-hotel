package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.Reserva.ReservaResponse;
import com.proyecto.sistema_hotel.entity.ReservaEntity;

@Component
public class ReservaMapper {

    public ReservaResponse toResponse(ReservaEntity entity) {

        if (entity == null) {
            return null;
        }

        ReservaResponse response = new ReservaResponse();

        response.setIdReserva(entity.getIdReserva());
        response.setFechaInicio(entity.getFechaInicio());
        response.setFechaFin(entity.getFechaFin());

        // Enum → String
        if (entity.getEstado() != null) {
            response.setEstado(entity.getEstado().name());
        }

        response.setCostoTotal(entity.getCostoTotal());

        // CUIDADO con Lazy Loading
        if (entity.getCliente() != null) {
            response.setIdCliente(entity.getCliente().getIdCliente());
        }

        if (entity.getHabitacion() != null) {
            response.setIdHabitacion(entity.getHabitacion().getIdHabitacion());
        }

        return response;
    }
}