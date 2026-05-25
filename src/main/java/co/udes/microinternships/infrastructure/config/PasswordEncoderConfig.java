package co.udes.microinternships.infrastructure.config;

import co.udes.microinternships.domain.port.out.PasswordEncoderPort;
import co.udes.microinternships.domain.vo.HashedPassword;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provee:
 *   - el bean PasswordEncoder de Spring Security (usado por la cadena
 *     de autenticación)
 *   - el adapter PasswordEncoderPort para que el dominio pueda cifrar
 *     contraseñas sin acoplarse a Spring Security.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public PasswordEncoderPort passwordEncoderPort(PasswordEncoder springEncoder) {
        return new PasswordEncoderPort() {
            @Override
            public HashedPassword encode(String rawPassword) {
                if (rawPassword == null || rawPassword.isBlank()) {
                    throw new IllegalArgumentException("La contraseña no puede estar vacía");
                }
                return HashedPassword.of(springEncoder.encode(rawPassword));
            }

            @Override
            public boolean matches(String rawPassword, HashedPassword hashed) {
                if (rawPassword == null || hashed == null) return false;
                return springEncoder.matches(rawPassword, hashed.value());
            }
        };
    }
}
