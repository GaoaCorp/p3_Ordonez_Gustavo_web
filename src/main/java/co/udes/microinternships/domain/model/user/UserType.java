package co.udes.microinternships.domain.model.user;

/**
 * Discriminador del tipo de usuario en el sistema.
 * Determina la subclase concreta y los permisos por defecto.
 */
public enum UserType {
    STUDENT,    // Estudiante: postula a tareas
    PUBLISHER,  // Publicador: publica tareas y contrata
    ADMIN       // Administrador del sistema
}
