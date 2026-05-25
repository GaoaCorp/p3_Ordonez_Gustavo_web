package co.udes.microinternships.domain.port.in.application;

import co.udes.microinternships.application.command.SubmitApplicationCommand;
import co.udes.microinternships.domain.model.application.Application;

public interface SubmitApplicationUseCase {
    Application execute(SubmitApplicationCommand command);
}
