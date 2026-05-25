package co.udes.microinternships.domain.model.message;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Mensaje del chat asociado a una Tarea. */
public class Message {

    private UUID id;
    private UUID taskId;
    private UUID senderId;
    private String content;
    private String attachment;
    private boolean read;
    private LocalDateTime sentAt;

    public Message(UUID id, UUID taskId, UUID senderId, String content,
                   String attachment, boolean read, LocalDateTime sentAt) {
        this.id = id;
        this.taskId = Objects.requireNonNull(taskId);
        this.senderId = Objects.requireNonNull(senderId);
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("El contenido no puede estar vacío");
        this.content = content.trim();
        this.attachment = attachment;
        this.read = read;
        this.sentAt = sentAt;
    }

    public static Message of(UUID taskId, UUID senderId, String content, String attachment) {
        return new Message(null, taskId, senderId, content, attachment, false, LocalDateTime.now());
    }

    public void markAsRead() { this.read = true; }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTaskId() { return taskId; }
    public UUID getSenderId() { return senderId; }
    public String getContent() { return content; }
    public String getAttachment() { return attachment; }
    public boolean isRead() { return read; }
    public LocalDateTime getSentAt() { return sentAt; }
}
