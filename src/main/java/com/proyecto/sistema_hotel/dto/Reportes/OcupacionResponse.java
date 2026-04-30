package com.proyecto.sistema_hotel.dto.Reportes;

public class OcupacionResponse {

    private Long habitacionesOcupadas;
    private Long totalHabitaciones;
    private Double porcentaje;

    public OcupacionResponse(Long habitacionesOcupadas, Long totalHabitaciones, Double porcentaje) {
        this.habitacionesOcupadas = habitacionesOcupadas;
        this.totalHabitaciones = totalHabitaciones;
        this.porcentaje = porcentaje;
    }

    public Long getHabitacionesOcupadas() {
        return habitacionesOcupadas;
    }

    public void setHabitacionesOcupadas(Long habitacionesOcupadas) {
        this.habitacionesOcupadas = habitacionesOcupadas;
    }

    public Long getTotalHabitaciones() {
        return totalHabitaciones;
    }

    public void setTotalHabitaciones(Long totalHabitaciones) {
        this.totalHabitaciones = totalHabitaciones;
    }

    public Double getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(Double porcentaje) {
        this.porcentaje = porcentaje;
    }
}
