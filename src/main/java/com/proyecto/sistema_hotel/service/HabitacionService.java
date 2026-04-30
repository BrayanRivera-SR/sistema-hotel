package com.proyecto.sistema_hotel.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import org.springframework.stereotype.Service;

import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionRequest;
import com.proyecto.sistema_hotel.dto.Habitacion.HabitacionResponse;
import com.proyecto.sistema_hotel.dto.Reserva.HistorialReservaResponse;
import com.proyecto.sistema_hotel.entity.HabitacionEntity;
import com.proyecto.sistema_hotel.entity.ReservaEntity;
import com.proyecto.sistema_hotel.entity.TipoHabitacionEntity;
import com.proyecto.sistema_hotel.enums.EstadoHabitacion;
import com.proyecto.sistema_hotel.mapper.HabitacionMapper;
import com.proyecto.sistema_hotel.repository.HabitacionRepository;
import com.proyecto.sistema_hotel.repository.ReservaRepository;
import com.proyecto.sistema_hotel.repository.TipoHabitacionRepository;

@Service
public class HabitacionService {

    private final HabitacionRepository repository;
    private final TipoHabitacionRepository tipoRepository;
    private final HabitacionMapper mapper;
    private final ReservaRepository reservaRepository;

    public HabitacionService(HabitacionRepository repository,
            TipoHabitacionRepository tipoRepository,
            HabitacionMapper mapper,
            ReservaRepository reservaRepository) {
        this.repository = repository;
        this.tipoRepository = tipoRepository;
        this.mapper = mapper;
        this.reservaRepository = reservaRepository;
    }

    public HabitacionResponse crear(HabitacionRequest request) {

        TipoHabitacionEntity tipo = tipoRepository.findById(request.getTipoHabitacionId())
                .orElseThrow(() -> new RuntimeException("Tipo no encontrado"));

        HabitacionEntity entity = mapper.toEntity(request, tipo);
        entity.setEstado(EstadoHabitacion.DISPONIBLE);

        entity = repository.save(entity);

        return mapper.toResponse(entity);
    }

    public List<HabitacionResponse> obtenerDisponibles(String inicio, String fin) {

        LocalDate fechaInicio = LocalDate.parse(inicio);
        LocalDate fechaFin = LocalDate.parse(fin);

        List<HabitacionEntity> disponibles = repository.buscarDisponibles(fechaInicio, fechaFin);

        return disponibles.stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<HabitacionResponse> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public HabitacionResponse actualizar(Long id, HabitacionRequest request) {

        HabitacionEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Habitación no encontrada"));

        TipoHabitacionEntity tipo = tipoRepository.findById(request.getTipoHabitacionId())
                .orElseThrow(() -> new RuntimeException("Tipo de habitación no encontrado"));

        // Actualizamos campos
        entity.setNumero(request.getNumero());
        entity.setPrecio(request.getPrecio());
        entity.setTipoHabitacion(tipo);

        // NO tocamos estado aquí (eso es RF08 separado)

        entity = repository.save(entity);

        return mapper.toResponse(entity);
    }

    public HabitacionResponse cambiarEstado(Long id, String estado) {

        HabitacionEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Habitacion no encontrada"));

        entity.setEstado(EstadoHabitacion.valueOf(estado));

        entity = repository.save(entity);

        return mapper.toResponse(entity);
    }

    public void eliminar(Long id) {

        HabitacionEntity entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Habitación no encontrada"));

        repository.delete(entity);
    }

    public long contarHabitacionesDisponibles() {
        return repository.countByEstado(EstadoHabitacion.DISPONIBLE);
    }

    public long contarDisponiblesPorFecha(LocalDate inicio, LocalDate fin) {
        return repository.contarDisponiblesPorFechas(inicio, fin);
    }

    public List<HabitacionResponse> filtrar(
            String estado,
            Long tipoId,
            BigDecimal precioMin,
            BigDecimal precioMax) {

        EstadoHabitacion estadoEnum = null;

        if (estado != null) {
            estadoEnum = EstadoHabitacion.valueOf(estado.toUpperCase());
        }

        List<HabitacionEntity> habitaciones = repository.filtrar(estadoEnum, tipoId, precioMin, precioMax);

        return habitaciones.stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<HistorialReservaResponse> obtenerHistorial(Long idHabitacion) {

        // Validar existencia
        HabitacionEntity habitacion = repository.findById(idHabitacion)
                .orElseThrow(() -> new RuntimeException("Habitación no encontrada"));

        List<ReservaEntity> reservas = reservaRepository.obtenerHistorialPorHabitacion(idHabitacion);

        return reservas.stream().map(r -> {

            HistorialReservaResponse dto = new HistorialReservaResponse();

            dto.setIdReserva(r.getIdReserva());
            dto.setFechaInicio(r.getFechaInicio());
            dto.setFechaFin(r.getFechaFin());
            dto.setEstado(r.getEstado().name());
            dto.setCostoTotal(r.getCostoTotal());

            if (r.getCliente() != null) {
                dto.setIdCliente(r.getCliente().getIdCliente());
                dto.setNombreCliente(r.getCliente().getNombre());
            }

            return dto;

        }).toList();
    }
}