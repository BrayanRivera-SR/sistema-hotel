package com.proyecto.sistema_hotel.chatbot1;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import com.proyecto.sistema_hotel.service.HabitacionService;
import com.proyecto.sistema_hotel.service.ClienteService;
import com.proyecto.sistema_hotel.service.ReservaService;

import java.time.LocalDate;

@Component
public class HotelTools {

    private final HabitacionService habitacionService;
    private final ClienteService clienteService;
    private final ReservaService reservaService;

    public HotelTools(HabitacionService habitacionService,
            ClienteService clienteService,
            ReservaService reservaService) {
        this.habitacionService = habitacionService;
        this.clienteService = clienteService;
        this.reservaService = reservaService;
    }

    @Tool(description = "Consulta las habitaciones disponibles entre dos fechas. Las fechas deben estar en formato yyyy-MM-dd.")
    public String consultarHabitacionesDisponibles(String fechaInicio, String fechaFin) {
        try {
            var habitaciones = habitacionService.obtenerDisponibles(fechaInicio, fechaFin);
            if (habitaciones.isEmpty())
                return "No hay habitaciones disponibles para esas fechas.";
            StringBuilder sb = new StringBuilder("Habitaciones disponibles:\n");
            habitaciones.forEach(h -> sb.append(String.format(
                    "- ID: %d | Número: %s | Precio: S/%.2f por noche | Tipo: %s\n",
                    h.getId(), h.getNumero(), h.getPrecio(), h.getTipoHabitacionNombre())));
            return sb.toString();
        } catch (Exception e) {
            return "Error al consultar habitaciones: " + e.getMessage();
        }
    }

    @Tool(description = "Busca un cliente por su número de documento de identidad (DNI o pasaporte).")
    public String buscarClientePorDocumento(String documento) {
        try {
            var cliente = clienteService.obtenerPorDocumento(documento);
            if (cliente == null)
                return "Cliente no encontrado con documento: " + documento;
            return String.format("Cliente encontrado - ID: %d | Nombre: %s %s | Correo: %s",
                    cliente.getId(), cliente.getNombre(), cliente.getApellido(), cliente.getCorreo());
        } catch (Exception e) {
            return "Error al buscar cliente: " + e.getMessage();
        }
    }

    @Tool(description = "Crea una reserva para un cliente. Requiere el ID del cliente, ID de la habitación, fecha de inicio y fecha de fin en formato yyyy-MM-dd.")
    public String crearReserva(Long idCliente, Long idHabitacion, String fechaInicio, String fechaFin) {
        try {
            var reserva = reservaService.crearReservaDesdeChatbot(
                    idCliente,
                    LocalDate.parse(fechaInicio),
                    LocalDate.parse(fechaFin),
                    idHabitacion);
            return String.format(
                    "✅ Reserva creada exitosamente:\n" +
                            "- ID Reserva: %d\n" +
                            "- ID Habitación: %d\n" +
                            "- Fecha inicio: %s\n" +
                            "- Fecha fin: %s\n" +
                            "- Costo total: S/%.2f\n" +
                            "- Estado: %s",
                    reserva.getIdReserva(),
                    reserva.getIdHabitacion(),
                    reserva.getFechaInicio(),
                    reserva.getFechaFin(),
                    reserva.getCostoTotal(),
                    reserva.getEstado());
        } catch (Exception e) {
            return "Error al crear la reserva: " + e.getMessage();
        }
    }

    @Tool(description = "Redirige al usuario a una sección del sistema como reservas, pagos o habitaciones.")
    public String redirigirA(String seccion) {
        return switch (seccion.toLowerCase()) {
            case "reservas" -> "REDIRECT:/reservas";
            case "habitaciones" -> "REDIRECT:/habitaciones";
            case "pagos" -> "REDIRECT:/pagos";
            default -> "REDIRECT:/inicio";
        };
    }
}