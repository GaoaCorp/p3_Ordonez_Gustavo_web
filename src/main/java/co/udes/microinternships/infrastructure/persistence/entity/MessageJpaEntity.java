package co.udes.microinternships.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "message",
        indexes = @Index(name = "idx_msg_task", columnList = "task_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MessageJpaEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(name = "task_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID taskId;

    @Column(name = "sender_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID senderId;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 255)
    private String attachment;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;
}
