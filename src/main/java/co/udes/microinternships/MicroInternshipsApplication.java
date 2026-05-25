package co.udes.microinternships;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * MicroInternships — Plataforma de micro pasantías universitarias.
 *
 * Arquitectura: Clean Architecture / Hexagonal
 *   ─ domain          (modelo, puertos, servicios, value objects, excepciones)
 *   ─ application     (casos de uso: commands + queries)
 *   ─ infrastructure  (adapters: JPA, Security, Email, Web/MVC, REST)
 *   ─ shared          (DTOs y mappers transversales)
 *
 * Universidad de Santander · Programación Web · 2026
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class MicroInternshipsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicroInternshipsApplication.class, args);
    }
}
