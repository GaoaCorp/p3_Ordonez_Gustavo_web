package co.udes.microinternships.domain.port.in.user;

import co.udes.microinternships.domain.model.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetUsersQuery {
    List<User> all();
    Optional<User> byId(UUID id);
    List<User> search(String term);
}
