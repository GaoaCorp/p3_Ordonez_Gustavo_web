package co.udes.microinternships.domain.port.in.role;

import co.udes.microinternships.application.command.CreateRoleCommand;
import co.udes.microinternships.domain.model.role.Role;

public interface CreateRoleUseCase {
    Role execute(CreateRoleCommand command);
}
