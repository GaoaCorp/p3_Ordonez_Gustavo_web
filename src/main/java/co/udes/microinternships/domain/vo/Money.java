package co.udes.microinternships.domain.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value Object inmutable para representar dinero (montos monetarios).
 *
 * Usa BigDecimal con escala fija de 2 decimales y modo HALF_UP, evitando
 * los problemas de precisión de double/float al manejar dinero.
 */
public record Money(BigDecimal amount, String currency) {

    public static final String COP = "COP";

    public Money {
        Objects.requireNonNull(amount, "El monto no puede ser null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo: " + amount);
        }
        Objects.requireNonNull(currency, "La moneda no puede ser null");
        if (currency.isBlank()) {
            throw new IllegalArgumentException("La moneda no puede estar vacía");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
        currency = currency.trim().toUpperCase();
    }

    public static Money cop(BigDecimal amount) {
        return new Money(amount, COP);
    }

    public static Money zero() {
        return cop(BigDecimal.ZERO);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);
        if (result.signum() < 0) {
            throw new IllegalArgumentException("Operación produciría un monto negativo");
        }
        return new Money(result, this.currency);
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public boolean isGreaterThan(Money other) {
        requireSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    private void requireSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "No se pueden operar montos de monedas distintas: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}
