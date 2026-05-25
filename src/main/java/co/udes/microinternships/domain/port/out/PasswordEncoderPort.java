package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.vo.HashedPassword;

/**
 * Puerto de salida para cifrar contraseñas.
 * La implementación adapta BCryptPasswordEncoder de Spring Security.
 */
public interface PasswordEncoderPort {
    HashedPassword encode(String rawPassword);
    boolean matches(String rawPassword, HashedPassword hashed);
}
