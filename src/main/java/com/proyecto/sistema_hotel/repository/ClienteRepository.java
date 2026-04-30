package com.proyecto.sistema_hotel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.proyecto.sistema_hotel.entity.ClienteEntity;
import com.proyecto.sistema_hotel.entity.ReservaEntity;

@Repository
public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {

    Optional<ClienteEntity> findByCorreo(String correo);

    Optional<ClienteEntity> findByDocumento(String documento);

    List<ReservaEntity> findByIdCliente(Long idCliente);
}
