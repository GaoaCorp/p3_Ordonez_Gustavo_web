package co.udes.microinternships.domain.exception;

import java.util.UUID;

public class PaymentNotFoundException extends NotFoundException {
    public PaymentNotFoundException(UUID id) {
        super("Pago no encontrado: " + id);
    }
}
