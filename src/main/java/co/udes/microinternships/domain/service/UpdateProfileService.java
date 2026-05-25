package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.UpdateProfileCommand;
import co.udes.microinternships.domain.exception.DuplicateEmailException;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.profile.UpdateProfileUseCase;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.domain.vo.FullName;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateProfileService implements UpdateProfileUseCase {

    private final UserRepositoryPort userRepository;
    private final UserDomainService userDomainService;

    public UpdateProfileService(UserRepositoryPort userRepository,
                                UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
    }

    @Override
    @Transactional
    public User execute(UpdateProfileCommand cmd) {
        User user = userDomainService.loadUser(cmd.userId());

        Email newEmail = Email.of(cmd.email());
        if (!user.getEmail().equals(newEmail)) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new DuplicateEmailException(newEmail.value());
            }
            user.changeEmail(newEmail);
        }
        user.rename(FullName.of(cmd.firstName(), cmd.lastName()));

        return userRepository.save(user);
    }
}
