package co.udes.microinternships.domain.vo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyTest {

    @Test
    void suma_dos_montos_de_la_misma_moneda() {
        Money a = Money.cop(new BigDecimal("100.00"));
        Money b = Money.cop(new BigDecimal("50.00"));
        assertEquals(new BigDecimal("150.00"), a.plus(b).amount());
    }

    @Test
    void no_acepta_montos_negativos() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.cop(new BigDecimal("-1.00")));
    }

    @Test
    void zero_es_zero() {
        assertTrue(Money.zero().isZero());
    }

    @Test
    void mayor_que() {
        assertTrue(Money.cop(new BigDecimal("100")).isGreaterThan(Money.cop(new BigDecimal("50"))));
        assertFalse(Money.cop(new BigDecimal("50")).isGreaterThan(Money.cop(new BigDecimal("100"))));
    }
}
