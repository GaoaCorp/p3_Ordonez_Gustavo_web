package co.udes.microinternships.shared.dto;

import co.udes.microinternships.domain.model.notification.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto(
        UUID id, UUID userId, NotificationType type,
        String title, String message, String link,
        boolean read, LocalDateTime sentAt
) {}
