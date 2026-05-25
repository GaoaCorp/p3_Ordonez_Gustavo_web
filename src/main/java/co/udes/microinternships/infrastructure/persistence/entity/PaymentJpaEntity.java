package co.udes.microinternships.infrastructure.persistence.entity;

import co.udes.microinternships.domain.model.payment.PaymentMethod;
import co.udes.microinternships.domain.model.payment.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_task", columnNames = "task_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PaymentJpaEntity extends BaseAuditEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @Column(name = "task_id", nullable = false, unique = true, columnDefinition = "VARCHAR(36)")
    private UUID taskId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency = "COP";

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(name = "release_date")
    private LocalDateTime releaseDate;

    @Column(name = "gateway_reference", length = 100)
    private String gatewayReference;
}
