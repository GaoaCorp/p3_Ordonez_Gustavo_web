package co.udes.microinternships.domain.port.in.user;

import java.util.UUID;

public interface DeleteUserUseCase {
    void execute(UUID userId);
}
