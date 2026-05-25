package co.udes.microinternships.domain.port.in.role;

import java.util.UUID;

public interface DeleteRoleUseCase {
    void execute(UUID roleId);
}
