package com.proyecto.sistema_hotel.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.proyecto.sistema_hotel.dto.Cliente.CrearClienteRequest;
import com.proyecto.sistema_hotel.dto.Reserva.ReservaResponse;
import com.proyecto.sistema_hotel.dto.Cliente.ClienteResponse;
import com.proyecto.sistema_hotel.entity.ClienteEntity;
import com.proyecto.sistema_hotel.entity.ReservaEntity;
import com.proyecto.sistema_hotel.mapper.ClienteMapper;
import com.proyecto.sistema_hotel.mapper.ReservaMapper;
import com.proyecto.sistema_hotel.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final ClienteMapper mapper;
    private final ReservaMapper reservaMapper;

    public ClienteService(ClienteRepository repository, ClienteMapper mapper, ReservaMapper reservaMapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.reservaMapper = reservaMapper;
    }

    public ClienteResponse crear(CrearClienteRequest request) {

        if (repository.findByCorreo(request.getCorreo()).isPresent()) {
            throw new RuntimeException("Correo ya registrado");
        }

        ClienteEntity entity = mapper.toEntity(request);

        return mapper.toResponse(repository.save(entity));
    }

    public List<ClienteResponse> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public ClienteResponse obtener(Long id) {
        ClienteEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        return mapper.toResponse(entity);
    }

    public ClienteResponse actualizar(Long id, CrearClienteRequest request) {

        ClienteEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        entity.setNombre(request.getNombre());
        entity.setApellido(request.getApellido());
        entity.setCorreo(request.getCorreo());

        return mapper.toResponse(repository.save(entity));
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    public ClienteEntity obtenerPorCorreo(String correo) {
        return repository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    public ClienteResponse obtenerPorDocumento(String documento) {
        return repository.findByDocumento(documento)
                .map(mapper::toResponse)
                .orElse(null);
    }

    public ClienteResponse obtenerClienteAutenticado() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        ClienteEntity cliente = repository.findByCorreo(email)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        return mapper.toResponse(cliente);
    }

    public ClienteResponse actualizarClienteAutenticado(CrearClienteRequest request) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        ClienteEntity cliente = repository.findByCorreo(email)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        cliente.setNombre(request.getNombre());
        cliente.setApellido(request.getApellido());
        cliente.setCorreo(request.getCorreo());

        return mapper.toResponse(repository.save(cliente));
    }
}