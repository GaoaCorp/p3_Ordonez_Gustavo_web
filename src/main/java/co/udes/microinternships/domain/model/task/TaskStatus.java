package co.udes.microinternships.domain.model.task;

/** Ciclo de vida de la Tarea (micropasantía). */
public enum TaskStatus {
    PUBLICADA,    // Visible y aceptando postulaciones
    EN_CURSO,     // Postulación aceptada, trabajo en marcha
    ENTREGADA,    // Estudiante entregó, esperando aprobación
    FINALIZADA,   // Aprobada y pagada al estudiante
    CANCELADA     // Cancelada por el publicador
}
