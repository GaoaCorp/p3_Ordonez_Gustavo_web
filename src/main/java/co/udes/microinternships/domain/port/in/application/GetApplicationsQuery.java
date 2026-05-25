package co.udes.microinternships.domain.port.in.application;

import co.udes.microinternships.domain.model.application.Application;

import java.util.List;
import java.util.UUID;

public interface GetApplicationsQuery {
    List<Application> byTask(UUID taskId);
    List<Application> byStudent(UUID studentId);
}
