package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.notification.Notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepositoryPort {
    Notification save(Notification n);
    Optional<Notification> findById(UUID id);
    List<Notification> findByUser(UUID userId);
    long countUnreadByUser(UUID userId);
    int markAllAsReadForUser(UUID userId);
}
