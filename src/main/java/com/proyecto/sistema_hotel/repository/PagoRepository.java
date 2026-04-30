package com.proyecto.sistema_hotel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.sistema_hotel.entity.PagoEntity;

@Repository
public interface PagoRepository extends JpaRepository<PagoEntity, Long> {

    Optional<PagoEntity> findByReservaIdReserva(Long idReserva);

    List<PagoEntity> findByReservaClienteIdCliente(Long idCliente);
}
