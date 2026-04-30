package com.proyecto.sistema_hotel.Stripe;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;

@Service
public class StripeService {

    private final String secretKey;

    public StripeService(String secretKey) {
        this.secretKey = secretKey;
        Stripe.apiKey = secretKey;
    }

    public PaymentIntent crearPaymentIntent(BigDecimal monto, String moneda) throws Exception {

        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Monto inválido");
        }

        Map<String, Object> params = new HashMap<>();

        // Stripe trabaja en centavos
        params.put("amount", monto.multiply(new BigDecimal(100)).intValue());

        params.put("currency", moneda);

        params.put("automatic_payment_methods", Map.of(
                "enabled", true,
                "allow_redirects", "never"));

        return PaymentIntent.create(params);
    }

    public PaymentIntent confirmar(String paymentIntentId) throws Exception {

        PaymentIntent intent = PaymentIntent.retrieve(paymentIntentId);

        Map<String, Object> params = new HashMap<>();

        // MÉTODO DE PRUEBA (TARJETA EXITOSA)
        params.put("payment_method", "pm_card_visa");

        return intent.confirm(params);
    }
}
