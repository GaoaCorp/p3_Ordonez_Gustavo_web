package co.udes.microinternships.domain.port.in.role;

import co.udes.microinternships.domain.model.role.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetRolesQuery {
    List<Role> all();
    Optional<Role> byId(UUID id);
    List<Role> search(String term);
}
