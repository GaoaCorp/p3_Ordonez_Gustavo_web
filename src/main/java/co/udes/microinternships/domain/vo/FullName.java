package co.udes.microinternships.domain.vo;

/**
 * Value Object inmutable para el nombre completo de un usuario.
 * Compuesto por nombre y apellido.
 */
public record FullName(String firstName, String lastName) {

    public FullName {
        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("El apellido no puede estar vacío");
        }
        firstName = firstName.trim();
        lastName = lastName.trim();
        if (firstName.length() > 60 || lastName.length() > 60) {
            throw new IllegalArgumentException("Nombre o apellido demasiado largos (máx 60)");
        }
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public static FullName of(String firstName, String lastName) {
        return new FullName(firstName, lastName);
    }
}
