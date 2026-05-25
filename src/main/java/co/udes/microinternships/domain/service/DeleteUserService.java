package co.udes.microinternships.domain.service;

import co.udes.microinternships.domain.exception.UserNotFoundException;
import co.udes.microinternships.domain.port.in.user.DeleteUserUseCase;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeleteUserService implements DeleteUserUseCase {

    private final UserRepositoryPort userRepository;

    public DeleteUserService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void execute(UUID userId) {
        if (userRepository.findById(userId).isEmpty()) {
            throw new UserNotFoundException(userId);
        }
        userRepository.deleteById(userId);
    }
}
