package co.udes.microinternships.domain.model.payment;

import co.udes.microinternships.domain.vo.Money;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Pago asociado a una Tarea bajo sistema de ESCROW.
 *
 * Flujo de estados:
 *   PENDIENTE → RETENIDO (al aceptar postulación)
 *              ├─→ LIBERADO (al aprobar entrega)
 *              └─→ REEMBOLSADO (si hay disputa)
 */
public class Payment {

    private UUID id;
    private UUID taskId;
    private Money amount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private LocalDateTime transactionDate;
    private LocalDateTime releaseDate;
    private String gatewayReference;

    public Payment(UUID id, UUID taskId, Money amount, PaymentMethod paymentMethod,
                   PaymentStatus status, LocalDateTime transactionDate,
                   LocalDateTime releaseDate, String gatewayReference) {
        this.id = id;
        this.taskId = Objects.requireNonNull(taskId);
        this.amount = Objects.requireNonNull(amount);
        if (amount.isZero()) throw new IllegalArgumentException("El monto debe ser mayor a 0");
        this.paymentMethod = Objects.requireNonNull(paymentMethod);
        this.status = status == null ? PaymentStatus.PENDIENTE : status;
        this.transactionDate = transactionDate;
        this.releaseDate = releaseDate;
        this.gatewayReference = gatewayReference;
    }

    public static Payment newPayment(UUID taskId, Money amount, PaymentMethod method) {
        return new Payment(null, taskId, amount, method, PaymentStatus.PENDIENTE,
                LocalDateTime.now(), null, null);
    }

    public void retainEscrow() {
        if (status != PaymentStatus.PENDIENTE) {
            throw new IllegalStateException("Solo PENDIENTE → RETENIDO. Actual: " + status);
        }
        this.status = PaymentStatus.RETENIDO;
    }

    public void release() {
        if (status != PaymentStatus.RETENIDO) {
            throw new IllegalStateException("Solo RETENIDO → LIBERADO. Actual: " + status);
        }
        this.status = PaymentStatus.LIBERADO;
        this.releaseDate = LocalDateTime.now();
    }

    public void refund() {
        if (status != PaymentStatus.RETENIDO) {
            throw new IllegalStateException("Solo RETENIDO → REEMBOLSADO. Actual: " + status);
        }
        this.status = PaymentStatus.REEMBOLSADO;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTaskId() { return taskId; }
    public Money getAmount() { return amount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public PaymentStatus getStatus() { return status; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public LocalDateTime getReleaseDate() { return releaseDate; }
    public String getGatewayReference() { return gatewayReference; }
    public void setGatewayReference(String ref) { this.gatewayReference = ref; }
}
