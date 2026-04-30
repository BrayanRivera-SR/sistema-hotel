package com.proyecto.sistema_hotel;

import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.stripe.model.PaymentIntent;

@SpringBootApplication
public class SistemaHotelApplication {

	public static void main(String[] args) {
		SpringApplication.run(SistemaHotelApplication.class, args);

		// Crear hash de contraseña
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		String hash = encoder.encode("123456");
		System.out.println("Hash de contraseña: 123456");
		System.out.println(hash);
	}

	@Bean
	public CommandLineRunner runner() {
		return args -> {
			// 1. Prueba de Hash
			BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
			System.out.println("\nHash de contraseña: 123456");
			System.out.println(encoder.encode("123456"));

			// 2. Prueba de Stripe
			try {
				System.out.println("Intentando prueba de Stripe...");
				PaymentIntent intent = PaymentIntent.create(Map.of(
						"amount", 1000,
						"currency", "usd"));
				System.out.println("[PRUEBA STRIPE]: OK - ID: " + intent.getId());
			} catch (Exception e) {
				System.out.println("[PRUEBA STRIPE]: FALLÓ - " + e.getMessage());
			}
		};
	}
}