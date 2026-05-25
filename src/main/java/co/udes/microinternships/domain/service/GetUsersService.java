package co.udes.microinternships.domain.service;

import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.user.GetUsersQuery;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetUsersService implements GetUsersQuery {

    private final UserRepositoryPort userRepository;

    public GetUsersService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> all() { return userRepository.findAll(); }

    @Override
    public Optional<User> byId(UUID id) { return userRepository.findById(id); }

    @Override
    public List<User> search(String term) {
        if (term == null || term.isBlank()) return userRepository.findAll();
        return userRepository.findByNameContaining(term.trim());
    }
}
