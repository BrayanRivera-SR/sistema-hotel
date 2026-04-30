package com.proyecto.sistema_hotel.dto.Habitacion;

import java.math.BigDecimal;

public class HabitacionRequest {

    private String numero;
    private BigDecimal precio;
    private String estado; // "DISPONIBLE", etc
    private Long tipoHabitacionId;

    // getters y setters
    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getTipoHabitacionId() {
        return tipoHabitacionId;
    }

    public void setTipoHabitacionId(Long tipoHabitacionId) {
        this.tipoHabitacionId = tipoHabitacionId;
    }
}
