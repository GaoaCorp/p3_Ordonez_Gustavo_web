package co.udes.microinternships.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuditLogJpaEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(name = "entity_name", length = 60)
    private String entityName;

    @Column(name = "entity_id", length = 60)
    private String entityId;

    @Column(name = "performed_by", length = 100)
    private String performedBy;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false)
    private LocalDateTime timestamp;
}
