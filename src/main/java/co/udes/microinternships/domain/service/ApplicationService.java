package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.SubmitApplicationCommand;
import co.udes.microinternships.domain.exception.DuplicateApplicationException;
import co.udes.microinternships.domain.model.application.Application;
import co.udes.microinternships.domain.port.in.application.GetApplicationsQuery;
import co.udes.microinternships.domain.port.in.application.SubmitApplicationUseCase;
import co.udes.microinternships.domain.port.out.ApplicationRepositoryPort;
import co.udes.microinternships.domain.vo.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ApplicationService implements SubmitApplicationUseCase, GetApplicationsQuery {

    private final ApplicationRepositoryPort applicationRepository;

    public ApplicationService(ApplicationRepositoryPort applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @Override
    @Transactional
    public Application execute(SubmitApplicationCommand cmd) {
        if (applicationRepository.existsByTaskAndStudent(cmd.taskId(), cmd.studentId())) {
            throw new DuplicateApplicationException();
        }
        Money proposal = cmd.economicProposal() != null ? Money.cop(cmd.economicProposal()) : null;
        Application app = Application.submit(cmd.taskId(), cmd.studentId(), cmd.message(), proposal);
        return applicationRepository.save(app);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> byTask(UUID taskId) {
        return applicationRepository.findByTask(taskId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> byStudent(UUID studentId) {
        return applicationRepository.findByStudent(studentId);
    }
}
