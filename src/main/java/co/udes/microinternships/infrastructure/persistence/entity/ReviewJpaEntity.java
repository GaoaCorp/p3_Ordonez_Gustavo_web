package co.udes.microinternships.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "review",
        uniqueConstraints = @UniqueConstraint(name = "uk_review_task_sender", columnNames = {"task_id", "sender_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReviewJpaEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(name = "task_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID taskId;

    @Column(name = "sender_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID senderId;

    @Column(name = "receiver_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID receiverId;

    @Column(nullable = false)
    private int score;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "review_date", nullable = false)
    private LocalDateTime reviewDate;
}
