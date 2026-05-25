package co.udes.microinternships.domain.port.in.profile;

import co.udes.microinternships.application.command.UpdateProfileCommand;
import co.udes.microinternships.domain.model.user.User;

public interface UpdateProfileUseCase {
    User execute(UpdateProfileCommand command);
}
