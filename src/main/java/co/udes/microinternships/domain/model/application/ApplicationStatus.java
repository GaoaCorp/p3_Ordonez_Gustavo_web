package co.udes.microinternships.domain.model.application;

/** Estados de una Postulación. */
public enum ApplicationStatus {
    PENDIENTE,    // Esperando decisión del publicador
    ACEPTADA,     // Estudiante seleccionado
    RECHAZADA,    // No fue elegido
    CANCELADA     // Estudiante retiró la postulación
}
