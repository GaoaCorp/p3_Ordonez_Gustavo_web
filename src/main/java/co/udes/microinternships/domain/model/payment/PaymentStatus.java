package co.udes.microinternships.domain.model.payment;

/**
 * Estados del Pago bajo modelo de ESCROW.
 *
 *  PENDIENTE → RETENIDO ──┬─► LIBERADO
 *                         └─► REEMBOLSADO
 */
public enum PaymentStatus {
    PENDIENTE,     // Aún no procesado
    RETENIDO,      // Retenido en escrow durante el desarrollo
    LIBERADO,      // Liberado al estudiante tras aprobación
    REEMBOLSADO    // Devuelto al publicador por disputa
}
