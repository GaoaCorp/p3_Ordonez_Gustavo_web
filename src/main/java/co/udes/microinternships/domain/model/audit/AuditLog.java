package co.udes.microinternships.domain.model.audit;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/** Registro de auditoría de acciones relevantes del sistema. */
public class AuditLog {

    private UUID id;
    private String action;
    private String entityName;
    private String entityId;
    private String performedBy;
    private String details;
    private LocalDateTime timestamp;

    public AuditLog(UUID id, String action, String entityName, String entityId,
                    String performedBy, String details, LocalDateTime timestamp) {
        this.id = id;
        this.action = Objects.requireNonNull(action);
        this.entityName = entityName;
        this.entityId = entityId;
        this.performedBy = performedBy;
        this.details = details;
        this.timestamp = timestamp == null ? LocalDateTime.now() : timestamp;
    }

    public static AuditLog of(String action, String entityName, String entityId,
                              String performedBy, String details) {
        return new AuditLog(null, action, entityName, entityId, performedBy, details, LocalDateTime.now());
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getAction() { return action; }
    public String getEntityName() { return entityName; }
    public String getEntityId() { return entityId; }
    public String getPerformedBy() { return performedBy; }
    public String getDetails() { return details; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
