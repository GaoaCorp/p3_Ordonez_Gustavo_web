package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.audit.AuditLog;
import co.udes.microinternships.domain.port.out.AuditLogRepositoryPort;
import co.udes.microinternships.infrastructure.persistence.entity.AuditLogJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditLogRepositoryAdapter implements AuditLogRepositoryPort {

    private final AuditLogJpaRepository jpa;

    public AuditLogRepositoryAdapter(AuditLogJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public AuditLog save(AuditLog log) {
        AuditLogJpaEntity e = new AuditLogJpaEntity();
        e.setId(log.getId());
        e.setAction(log.getAction());
        e.setEntityName(log.getEntityName());
        e.setEntityId(log.getEntityId());
        e.setPerformedBy(log.getPerformedBy());
        e.setDetails(log.getDetails());
        e.setTimestamp(log.getTimestamp());
        AuditLogJpaEntity saved = jpa.save(e);
        return toDomain(saved);
    }

    @Override
    public List<AuditLog> findAll() {
        return jpa.findAll().stream().map(this::toDomain).toList();
    }

    private AuditLog toDomain(AuditLogJpaEntity e) {
        return new AuditLog(e.getId(), e.getAction(), e.getEntityName(), e.getEntityId(),
                e.getPerformedBy(), e.getDetails(), e.getTimestamp());
    }
}
