package co.udes.microinternships.domain.vo;

import java.util.regex.Pattern;

/**
 * Value Object inmutable que representa una dirección de correo electrónico
 * válida. Se normaliza a minúsculas y se valida en construcción.
 */
public record Email(String value) {

    private static final Pattern PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$"
    );

    public Email {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("El email no puede estar vacío");
        }
        value = value.trim().toLowerCase();
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Formato de email inválido: " + value);
        }
    }

    public static Email of(String raw) {
        return new Email(raw);
    }

    @Override
    public String toString() {
        return value;
    }
}
