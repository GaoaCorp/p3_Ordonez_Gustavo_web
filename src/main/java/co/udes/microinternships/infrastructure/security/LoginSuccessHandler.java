package co.udes.microinternships.infrastructure.security;

import co.udes.microinternships.domain.port.in.auth.LoginAuditUseCase;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Se ejecuta tras un login exitoso. Registra el evento en el audit log
 * y dispara una notificación in-app + email al usuario.
 */
@Component
public class LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(LoginSuccessHandler.class);

    private final UserRepositoryPort userRepository;
    private final LoginAuditUseCase loginAuditUseCase;

    public LoginSuccessHandler(UserRepositoryPort userRepository,
                               LoginAuditUseCase loginAuditUseCase) {
        this.userRepository = userRepository;
        this.loginAuditUseCase = loginAuditUseCase;
        setDefaultTargetUrl("/");
        setAlwaysUseDefaultTargetUrl(false);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        try {
            String email = authentication.getName();
            String ip = extractIp(request);
            userRepository.findByEmail(Email.of(email))
                    .ifPresent(u -> loginAuditUseCase.recordSuccessfulLogin(u.getId(), ip));
        } catch (Exception ex) {
            // No queremos romper el login si auditoría falla.
            log.warn("No se pudo registrar auditoría de login: {}", ex.getMessage());
        }

        super.onAuthenticationSuccess(request, response, authentication);
    }

    private String extractIp(HttpServletRequest request) {
        String xfwd = request.getHeader("X-Forwarded-For");
        if (xfwd != null && !xfwd.isBlank()) {
            return xfwd.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
