package co.udes.microinternships.domain.port.in.user;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.domain.model.user.User;

public interface RegisterUserUseCase {
    User execute(RegisterUserCommand command);
}
