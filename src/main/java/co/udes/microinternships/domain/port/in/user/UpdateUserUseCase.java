package co.udes.microinternships.domain.port.in.user;

import co.udes.microinternships.application.command.UpdateUserCommand;
import co.udes.microinternships.domain.model.user.User;

public interface UpdateUserUseCase {
    User execute(UpdateUserCommand command);
}
