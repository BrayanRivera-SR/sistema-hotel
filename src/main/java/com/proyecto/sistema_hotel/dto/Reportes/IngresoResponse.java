package com.proyecto.sistema_hotel.dto.Reportes;

public class IngresoResponse {

    private Double totalIngresos;

    public IngresoResponse(Double totalIngresos) {
        this.totalIngresos = totalIngresos;
    }

    public Double getTotalIngresos() {
        return totalIngresos;
    }

    public void setTotalIngresos(Double totalIngresos) {
        this.totalIngresos = totalIngresos;
    }
}