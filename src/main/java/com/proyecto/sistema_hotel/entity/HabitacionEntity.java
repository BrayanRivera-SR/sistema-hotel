package com.proyecto.sistema_hotel.entity;

import jakarta.persistence.*;

import java.util.List;
import java.math.BigDecimal;

import com.proyecto.sistema_hotel.enums.EstadoHabitacion;

@Entity
@Table(name = "habitacion")
public class HabitacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHabitacion;

    @Column(nullable = false, unique = true)
    private String numero;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Enumerated(EnumType.STRING)
    private EstadoHabitacion estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo", nullable = false)
    private TipoHabitacionEntity tipoHabitacion;

    @OneToMany(mappedBy = "habitacion", fetch = FetchType.LAZY)
    private List<ReservaEntity> reservas;

    public HabitacionEntity() {
    }

    public HabitacionEntity(Long idHabitacion, String numero, BigDecimal precio, EstadoHabitacion estado) {
        this.idHabitacion = idHabitacion;
        this.numero = numero;
        this.precio = precio;
        this.estado = estado;
    }

    public Long getIdHabitacion() {
        return idHabitacion;
    }

    public void setIdHabitacion(Long idHabitacion) {
        this.idHabitacion = idHabitacion;
    }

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

    public EstadoHabitacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoHabitacion estado) {
        this.estado = estado;
    }

    public TipoHabitacionEntity getTipoHabitacion() {
        return tipoHabitacion;
    }

    public void setTipoHabitacion(TipoHabitacionEntity tipoHabitacion) {
        this.tipoHabitacion = tipoHabitacion;
    }

    public List<ReservaEntity> getReservas() {
        return reservas;
    }

    public void setReservas(List<ReservaEntity> reservas) {
        this.reservas = reservas;
    }
}