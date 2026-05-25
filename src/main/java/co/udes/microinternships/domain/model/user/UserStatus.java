package co.udes.microinternships.domain.model.user;

/** Estado del usuario en el sistema. */
public enum UserStatus {
    ACTIVE,    // puede iniciar sesión y operar
    INACTIVE,  // dado de baja (no puede iniciar sesión)
    LOCKED;    // bloqueado tras múltiples intentos fallidos

    public boolean canLogin() {
        return this == ACTIVE;
    }
}
