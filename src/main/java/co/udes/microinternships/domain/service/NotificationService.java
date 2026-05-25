package co.udes.microinternships.domain.service;

import co.udes.microinternships.domain.model.notification.Notification;
import co.udes.microinternships.domain.model.notification.NotificationType;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.notification.CreateNotificationUseCase;
import co.udes.microinternships.domain.port.in.notification.GetNotificationsQuery;
import co.udes.microinternships.domain.port.out.EmailSenderPort;
import co.udes.microinternships.domain.port.out.NotificationRepositoryPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService implements CreateNotificationUseCase, GetNotificationsQuery {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepositoryPort notificationRepository;
    private final UserRepositoryPort userRepository;
    private final EmailSenderPort emailSender;

    public NotificationService(NotificationRepositoryPort notificationRepository,
                               UserRepositoryPort userRepository,
                               EmailSenderPort emailSender) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.emailSender = emailSender;
    }

    @Override
    @Transactional
    public Notification execute(UUID userId, NotificationType type, String title,
                                String message, String link) {
        // 1. Persiste la notificación in-app
        Notification n = Notification.create(userId, type, title, message, link);
        n = notificationRepository.save(n);

        // 2. Intenta enviar también por email (si está habilitado y el usuario existe)
        userRepository.findById(userId).ifPresent(u -> sendEmailSafely(u, type, title, message));

        return n;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> ofUser(UUID userId) {
        return notificationRepository.findByUser(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return notificationRepository.countUnreadByUser(userId);
    }

    @Override
    @Transactional
    public int markAllAsRead(UUID userId) {
        return notificationRepository.markAllAsReadForUser(userId);
    }

    private void sendEmailSafely(User user, NotificationType type, String title, String message) {
        try {
            String subject = "[MicroInternships] " + title;
            String body = """
                    <html><body style="font-family: sans-serif; padding: 16px;">
                      <h2 style="color:#1d4ed8;">%s</h2>
                      <p>Hola <b>%s</b>,</p>
                      <p>%s</p>
                      <hr>
                      <small>Tipo: %s · MicroInternships UDES</small>
                    </body></html>
                    """.formatted(title, user.getName().firstName(), message, type);
            emailSender.sendHtml(user.getEmail().value(), subject, body);
        } catch (Exception ex) {
            // El email es un side effect best-effort; si falla, NO debe romper la notificación in-app
            log.warn("No se pudo enviar email a {}: {}", user.getEmail().value(), ex.getMessage());
        }
    }
}
