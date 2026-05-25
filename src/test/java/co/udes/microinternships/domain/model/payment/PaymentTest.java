package co.udes.microinternships.domain.model.payment;

import co.udes.microinternships.domain.vo.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    @Test
    void flujo_completo_de_escrow() {
        Payment p = Payment.newPayment(UUID.randomUUID(),
                Money.cop(new BigDecimal("100000")), PaymentMethod.PSE);

        assertEquals(PaymentStatus.PENDIENTE, p.getStatus());

        p.retainEscrow();
        assertEquals(PaymentStatus.RETENIDO, p.getStatus());

        p.release();
        assertEquals(PaymentStatus.LIBERADO, p.getStatus());
        assertNotNull(p.getReleaseDate());
    }

    @Test
    void no_se_puede_liberar_un_pago_pendiente() {
        Payment p = Payment.newPayment(UUID.randomUUID(),
                Money.cop(new BigDecimal("100000")), PaymentMethod.NEQUI);
        assertThrows(IllegalStateException.class, p::release);
    }

    @Test
    void no_se_puede_reembolsar_un_pago_pendiente() {
        Payment p = Payment.newPayment(UUID.randomUUID(),
                Money.cop(new BigDecimal("100000")), PaymentMethod.TARJETA);
        assertThrows(IllegalStateException.class, p::refund);
    }
}
