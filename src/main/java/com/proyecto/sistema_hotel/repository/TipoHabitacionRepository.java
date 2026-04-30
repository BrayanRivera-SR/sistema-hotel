package com.proyecto.sistema_hotel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.sistema_hotel.entity.TipoHabitacionEntity;

@Repository
public interface TipoHabitacionRepository extends JpaRepository<TipoHabitacionEntity, Long> {
}
