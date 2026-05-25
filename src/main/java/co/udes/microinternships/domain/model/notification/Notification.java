package co.udes.microinternships.domain.model.notification;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Notificación dirigida a un usuario. */
public class Notification {

    private UUID id;
    private UUID userId;
    private NotificationType type;
    private String title;
    private String message;
    private String link;
    private boolean read;
    private LocalDateTime sentAt;

    public Notification(UUID id, UUID userId, NotificationType type, String title,
                        String message, String link, boolean read, LocalDateTime sentAt) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId);
        this.type = Objects.requireNonNull(type);
        this.title = Objects.requireNonNull(title);
        this.message = message;
        this.link = link;
        this.read = read;
        this.sentAt = sentAt;
    }

    public static Notification create(UUID userId, NotificationType type,
                                      String title, String message, String link) {
        return new Notification(null, userId, type, title, message, link, false, LocalDateTime.now());
    }

    public void markAsRead() { this.read = true; }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getLink() { return link; }
    public boolean isRead() { return read; }
    public LocalDateTime getSentAt() { return sentAt; }
}
