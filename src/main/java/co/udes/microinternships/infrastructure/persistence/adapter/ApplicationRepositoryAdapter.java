package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.application.Application;
import co.udes.microinternships.domain.port.out.ApplicationRepositoryPort;
import co.udes.microinternships.domain.vo.Money;
import co.udes.microinternships.infrastructure.persistence.entity.ApplicationJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.ApplicationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class ApplicationRepositoryAdapter implements ApplicationRepositoryPort {

    private final ApplicationJpaRepository jpa;

    public ApplicationRepositoryAdapter(ApplicationJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Application save(Application app) {
        ApplicationJpaEntity e = app.getId() != null
                ? jpa.findById(app.getId()).orElse(new ApplicationJpaEntity())
                : new ApplicationJpaEntity();
        e.setTaskId(app.getTaskId());
        e.setStudentId(app.getStudentId());
        e.setMessage(app.getMessage());
        e.setEconomicProposal(app.getEconomicProposal() != null ? app.getEconomicProposal().amount() : null);
        e.setStatus(app.getStatus());
        if (e.getApplicationDate() == null) e.setApplicationDate(app.getApplicationDate());
        return toDomain(jpa.save(e));
    }

    @Override
    public Optional<Application> findById(UUID id) { return jpa.findById(id).map(this::toDomain); }

    @Override
    public boolean existsByTaskAndStudent(UUID t, UUID s) { return jpa.existsByTaskIdAndStudentId(t, s); }

    @Override
    public List<Application> findByTask(UUID t) { return jpa.findByTaskId(t).stream().map(this::toDomain).toList(); }

    @Override
    public List<Application> findByStudent(UUID s) { return jpa.findByStudentId(s).stream().map(this::toDomain).toList(); }

    @Override
    public void deleteById(UUID id) { jpa.deleteById(id); }

    private Application toDomain(ApplicationJpaEntity e) {
        Money proposal = e.getEconomicProposal() != null ? Money.cop(e.getEconomicProposal()) : null;
        return new Application(e.getId(), e.getTaskId(), e.getStudentId(), e.getMessage(),
                proposal, e.getStatus(), e.getApplicationDate());
    }
}
