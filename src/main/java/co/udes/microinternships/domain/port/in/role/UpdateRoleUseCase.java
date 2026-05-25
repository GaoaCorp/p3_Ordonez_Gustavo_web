package co.udes.microinternships.domain.port.in.role;

import co.udes.microinternships.application.command.UpdateRoleCommand;
import co.udes.microinternships.domain.model.role.Role;

public interface UpdateRoleUseCase {
    Role execute(UpdateRoleCommand command);
}
