package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.payment.Payment;
import co.udes.microinternships.domain.port.out.PaymentRepositoryPort;
import co.udes.microinternships.domain.vo.Money;
import co.udes.microinternships.infrastructure.persistence.entity.PaymentJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.PaymentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PaymentRepositoryAdapter implements PaymentRepositoryPort {

    private final PaymentJpaRepository jpa;

    public PaymentRepositoryAdapter(PaymentJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Payment save(Payment p) {
        PaymentJpaEntity e = p.getId() != null
                ? jpa.findById(p.getId()).orElse(new PaymentJpaEntity())
                : new PaymentJpaEntity();
        e.setTaskId(p.getTaskId());
        e.setAmount(p.getAmount().amount());
        e.setCurrency(p.getAmount().currency());
        e.setPaymentMethod(p.getPaymentMethod());
        e.setStatus(p.getStatus());
        if (e.getTransactionDate() == null) e.setTransactionDate(p.getTransactionDate());
        e.setReleaseDate(p.getReleaseDate());
        e.setGatewayReference(p.getGatewayReference());
        return toDomain(jpa.save(e));
    }

    @Override
    public Optional<Payment> findById(UUID id) { return jpa.findById(id).map(this::toDomain); }

    @Override
    public Optional<Payment> findByTask(UUID t) { return jpa.findByTaskId(t).map(this::toDomain); }

    private Payment toDomain(PaymentJpaEntity e) {
        return new Payment(e.getId(), e.getTaskId(),
                new Money(e.getAmount(), e.getCurrency()),
                e.getPaymentMethod(), e.getStatus(),
                e.getTransactionDate(), e.getReleaseDate(), e.getGatewayReference());
    }
}
