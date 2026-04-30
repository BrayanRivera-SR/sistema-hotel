package com.proyecto.sistema_hotel.mapper;

import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.dto.Pagos.PagoResponse;
import com.proyecto.sistema_hotel.entity.PagoEntity;

@Component
public class PagoMapper {

    public PagoResponse toResponse(PagoEntity entity) {

        if (entity == null) {
            return null;
        }

        PagoResponse response = new PagoResponse();

        response.setIdPago(entity.getIdPago());

        // Enum → String
        if (entity.getEstadoPago() != null) {
            response.setEstadoPago(entity.getEstadoPago().name());
        }

        response.setMonto(entity.getMonto());
        response.setFechaPago(entity.getFechaPago());

        // Cuidado con Lazy Loading
        if (entity.getReserva() != null) {
            response.setIdReserva(entity.getReserva().getIdReserva());
        }

        return response;
    }
}
