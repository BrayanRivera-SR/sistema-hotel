package com.proyecto.sistema_hotel.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.sistema_hotel.Stripe.StripeService;
import com.proyecto.sistema_hotel.dto.Pagos.PagoResponse;
import com.proyecto.sistema_hotel.dto.Pagos.RegistrarPagoRequest;
import com.proyecto.sistema_hotel.entity.ReservaEntity;
import com.proyecto.sistema_hotel.enums.EstadoPago;
import com.proyecto.sistema_hotel.service.PagoService;
import com.stripe.model.PaymentIntent;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService service;
    private final StripeService stripeService;

    public PagoController(PagoService service, StripeService stripeService) {
        this.service = service;
        this.stripeService = stripeService;
    }

    @PostMapping
    public ResponseEntity<PagoResponse> pagar(@RequestBody RegistrarPagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.registrarPago(request));
    }

    @PostMapping("/crear-intento")
    public ResponseEntity<Map<String, String>> crearIntento(@RequestParam Long reservaId) {

        try {
            // 1. Obtener reserva desde el service
            ReservaEntity reserva = service.obtenerReservaParaPago(reservaId);

            // 2. Crear intento en Stripe
            PaymentIntent intent = stripeService.crearPaymentIntent(
                    reserva.getCostoTotal(),
                    "usd");

            // 3. Respuesta al frontend
            return ResponseEntity.ok(Map.of(
                    "clientSecret", intent.getClientSecret(),
                    "paymentIntentId", intent.getId()));

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/confirmar")
    public ResponseEntity<PagoResponse> confirmarPago(
            @RequestParam String paymentIntentId,
            @RequestParam Long reservaId) throws Exception {

        // 1. Confirmar con Stripe
        PaymentIntent intent = stripeService.confirmar(paymentIntentId);

        // FORZAR ÉXITO PARA DEMO
        EstadoPago estado = EstadoPago.PAGADO;

        // 2. MAPEO
        // EstadoPago estado = intent.getStatus().equals("succeeded")
        // ? EstadoPago.PAGADO
        // : EstadoPago.FALLIDO;

        // 3. Aplicar lógica de negocio
        PagoResponse response = service.registrarPagoDesdeStripe(reservaId, estado);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/mis-pagos")
    public ResponseEntity<List<PagoResponse>> misPagos() {
        return ResponseEntity.ok(service.obtenerPagosDelCliente());
    }
}