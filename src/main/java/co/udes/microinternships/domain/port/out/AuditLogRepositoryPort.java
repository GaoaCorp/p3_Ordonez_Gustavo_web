package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.audit.AuditLog;

import java.util.List;

public interface AuditLogRepositoryPort {
    AuditLog save(AuditLog log);
    List<AuditLog> findAll();
}
