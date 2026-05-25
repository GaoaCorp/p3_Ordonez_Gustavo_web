package co.udes.microinternships.domain.port.in.auth;

import java.util.UUID;

/** Caso de uso: registrar evento de login exitoso (notifica + audita). */
public interface LoginAuditUseCase {
    void recordSuccessfulLogin(UUID userId, String ip);
}
