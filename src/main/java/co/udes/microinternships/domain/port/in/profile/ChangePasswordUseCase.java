package co.udes.microinternships.domain.port.in.profile;

import co.udes.microinternships.application.command.ChangePasswordCommand;

public interface ChangePasswordUseCase {
    void execute(ChangePasswordCommand command);
}
