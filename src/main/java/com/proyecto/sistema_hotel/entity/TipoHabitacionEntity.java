package com.proyecto.sistema_hotel.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "tipo_habitacion")
public class TipoHabitacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo") // Especificamos el nombre exacto del SQL
    private Long idTipo;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(columnDefinition = "TEXT") // Mapeo exacto para el tipo TEXT de SQL
    private String descripcion;

    @Column(nullable = false)
    private Integer capacidad;

    // Relación inversa: Un tipo tiene muchas habitaciones
    @OneToMany(mappedBy = "tipoHabitacion", fetch = FetchType.LAZY)
    private List<HabitacionEntity> habitaciones;

    public TipoHabitacionEntity() {
    }

    public TipoHabitacionEntity(Long idTipo, String nombre, String descripcion, Integer capacidad) {
        this.idTipo = idTipo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.capacidad = capacidad;
    }

    public Long getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(Long idTipo) {
        this.idTipo = idTipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }

    public List<HabitacionEntity> getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(List<HabitacionEntity> habitaciones) {
        this.habitaciones = habitaciones;
    }
}