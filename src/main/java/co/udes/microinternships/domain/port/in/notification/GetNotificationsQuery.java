package co.udes.microinternships.domain.port.in.notification;

import co.udes.microinternships.domain.model.notification.Notification;

import java.util.List;
import java.util.UUID;

public interface GetNotificationsQuery {
    List<Notification> ofUser(UUID userId);
    long unreadCount(UUID userId);
    int markAllAsRead(UUID userId);
}
