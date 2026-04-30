package com.proyecto.sistema_hotel.dto.Reportes;

import java.time.LocalDate;

public class ReservaPorFechaResponse {

    private LocalDate fecha;
    private Long cantidad;

    public ReservaPorFechaResponse(LocalDate fecha, Long cantidad) {
        this.fecha = fecha;
        this.cantidad = cantidad;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Long getCantidad() {
        return cantidad;
    }

    public void setCantidad(Long cantidad) {
        this.cantidad = cantidad;
    }
}
