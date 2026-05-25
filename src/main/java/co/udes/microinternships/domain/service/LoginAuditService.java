package co.udes.microinternships.domain.service;

import co.udes.microinternships.domain.model.audit.AuditLog;
import co.udes.microinternships.domain.model.notification.NotificationType;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.auth.LoginAuditUseCase;
import co.udes.microinternships.domain.port.in.notification.CreateNotificationUseCase;
import co.udes.microinternships.domain.port.out.AuditLogRepositoryPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class LoginAuditService implements LoginAuditUseCase {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final UserRepositoryPort userRepository;
    private final AuditLogRepositoryPort auditLogRepository;
    private final CreateNotificationUseCase notificationUseCase;

    public LoginAuditService(UserRepositoryPort userRepository,
                             AuditLogRepositoryPort auditLogRepository,
                             CreateNotificationUseCase notificationUseCase) {
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.notificationUseCase = notificationUseCase;
    }

    @Override
    @Transactional
    public void recordSuccessfulLogin(UUID userId, String ip) {
        userRepository.findById(userId).ifPresent(user -> {
            LocalDateTime now = LocalDateTime.now();
            user.registerLogin(now);
            userRepository.save(user);

            // Audit log
            auditLogRepository.save(AuditLog.of(
                    "LOGIN",
                    "User",
                    userId.toString(),
                    user.getEmail().value(),
                    "Login exitoso desde " + ip
            ));

            // Notificación in-app + email
            String title = "Inicio de sesión";
            String msg = String.format("Inicio de sesión desde %s el %s", ip, now.format(FMT));
            notificationUseCase.execute(userId, NotificationType.SEGURIDAD, title, msg, "/notifications");
        });
    }
}
