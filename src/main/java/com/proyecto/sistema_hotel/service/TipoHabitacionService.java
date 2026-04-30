package com.proyecto.sistema_hotel.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionRequest;
import com.proyecto.sistema_hotel.dto.TipoHabitacion.TipoHabitacionResponse;
import com.proyecto.sistema_hotel.entity.TipoHabitacionEntity;
import com.proyecto.sistema_hotel.mapper.TipoHabitacionMapper;
import com.proyecto.sistema_hotel.repository.TipoHabitacionRepository;

@Service
public class TipoHabitacionService {

    private final TipoHabitacionRepository repository;
    private final TipoHabitacionMapper mapper;

    public TipoHabitacionService(TipoHabitacionRepository repository,
            TipoHabitacionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public TipoHabitacionResponse crear(TipoHabitacionRequest request) {

        TipoHabitacionEntity entity = mapper.toEntity(request);

        entity = repository.save(entity);

        return mapper.toResponse(entity);
    }

    public List<TipoHabitacionResponse> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public TipoHabitacionResponse actualizar(Long id, TipoHabitacionRequest request) {

        TipoHabitacionEntity tipo = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado"));

        tipo.setNombre(request.getNombre());
        tipo.setDescripcion(request.getDescripcion());
        tipo.setCapacidad(request.getCapacidad());

        return mapper.toResponse(repository.save(tipo));
    }

    public void eliminar(Long id) {

        TipoHabitacionEntity tipo = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado"));

        // VALIDACIÓN IMPORTANTE
        if (!tipo.getHabitaciones().isEmpty()) {
            throw new RuntimeException("No se puede eliminar un tipo en uso");
        }

        repository.delete(tipo);
    }
}
