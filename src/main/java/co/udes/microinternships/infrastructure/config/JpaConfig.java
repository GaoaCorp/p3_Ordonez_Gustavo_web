package co.udes.microinternships.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Configuración JPA: provee el AuditorAware que rellena los campos
 * @CreatedBy y @LastModifiedBy de BaseAuditEntity con el email del
 * usuario autenticado (o "system" si no hay sesión).
 */
@Configuration
public class JpaConfig {

    @Bean(name = "auditorAware")
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication.getName() == null
                    || "anonymousUser".equals(authentication.getName())) {
                return Optional.of("system");
            }
            return Optional.of(authentication.getName());
        };
    }
}
