package co.udes.microinternships.domain.port.in.notification;

import co.udes.microinternships.domain.model.notification.Notification;
import co.udes.microinternships.domain.model.notification.NotificationType;

import java.util.UUID;

public interface CreateNotificationUseCase {
    Notification execute(UUID userId, NotificationType type, String title, String message, String link);
}
