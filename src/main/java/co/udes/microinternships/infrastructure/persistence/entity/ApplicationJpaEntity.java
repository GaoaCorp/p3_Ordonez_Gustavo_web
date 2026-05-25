package co.udes.microinternships.infrastructure.persistence.entity;

import co.udes.microinternships.domain.model.application.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "application",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_application_task_student",
                columnNames = {"task_id", "student_id"})
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ApplicationJpaEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(name = "task_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID taskId;

    @Column(name = "student_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID studentId;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "economic_proposal", precision = 12, scale = 2)
    private BigDecimal economicProposal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;
}
