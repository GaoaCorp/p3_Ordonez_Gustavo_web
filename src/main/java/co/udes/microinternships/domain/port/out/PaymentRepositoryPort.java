package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.payment.Payment;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepositoryPort {
    Payment save(Payment payment);
    Optional<Payment> findById(UUID id);
    Optional<Payment> findByTask(UUID taskId);
}
