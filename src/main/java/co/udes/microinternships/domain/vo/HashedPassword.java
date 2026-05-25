package co.udes.microinternships.domain.vo;

/**
 * Value Object inmutable que representa una contraseña ya cifrada (hash BCrypt).
 *
 * No exponemos la contraseña en claro en ninguna parte del dominio — el dominio
 * solo conoce hashes. El cifrado se hace en la capa de aplicación/infraestructura
 * antes de construir el VO.
 */
public record HashedPassword(String value) {

    public HashedPassword {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("La contraseña hasheada no puede estar vacía");
        }
        // Valida que sea un hash BCrypt (32+ chars, formato $2a$ / $2b$ / $2y$)
        if (!value.startsWith("$2a$") && !value.startsWith("$2b$") && !value.startsWith("$2y$")) {
            throw new IllegalArgumentException(
                    "El valor proporcionado no parece un hash BCrypt válido. " +
                    "Asegúrate de cifrarla con PasswordEncoder.encode() antes de construir el VO."
            );
        }
    }

    public static HashedPassword of(String hash) {
        return new HashedPassword(hash);
    }

    @Override
    public String toString() {
        return "HashedPassword[****]"; // nunca expongas el hash en logs
    }
}
