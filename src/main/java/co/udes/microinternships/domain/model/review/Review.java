package co.udes.microinternships.domain.model.review;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Calificación bidireccional entre Student y Publisher sobre una Tarea. */
public class Review {

    private UUID id;
    private UUID taskId;
    private UUID senderId;
    private UUID receiverId;
    private int score;
    private String comment;
    private LocalDateTime reviewDate;

    public Review(UUID id, UUID taskId, UUID senderId, UUID receiverId,
                  int score, String comment, LocalDateTime reviewDate) {
        this.id = id;
        this.taskId = Objects.requireNonNull(taskId);
        this.senderId = Objects.requireNonNull(senderId);
        this.receiverId = Objects.requireNonNull(receiverId);
        if (score < 1 || score > 5) {
            throw new IllegalArgumentException("Score debe estar entre 1 y 5");
        }
        this.score = score;
        this.comment = comment;
        this.reviewDate = reviewDate;
    }

    public static Review of(UUID taskId, UUID senderId, UUID receiverId, int score, String comment) {
        return new Review(null, taskId, senderId, receiverId, score, comment, LocalDateTime.now());
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTaskId() { return taskId; }
    public UUID getSenderId() { return senderId; }
    public UUID getReceiverId() { return receiverId; }
    public int getScore() { return score; }
    public String getComment() { return comment; }
    public LocalDateTime getReviewDate() { return reviewDate; }
}
