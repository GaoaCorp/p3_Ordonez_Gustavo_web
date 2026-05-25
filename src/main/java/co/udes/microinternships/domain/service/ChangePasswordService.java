package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.ChangePasswordCommand;
import co.udes.microinternships.domain.exception.PasswordMismatchException;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.profile.ChangePasswordUseCase;
import co.udes.microinternships.domain.port.out.PasswordEncoderPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangePasswordService implements ChangePasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final UserDomainService userDomainService;

    public ChangePasswordService(UserRepositoryPort userRepository,
                                 PasswordEncoderPort passwordEncoder,
                                 UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userDomainService = userDomainService;
    }

    @Override
    @Transactional
    public void execute(ChangePasswordCommand cmd) {
        User user = userDomainService.loadUser(cmd.userId());
        if (!passwordEncoder.matches(cmd.currentPassword(), user.getPassword())) {
            throw new PasswordMismatchException();
        }
        user.changePassword(passwordEncoder.encode(cmd.newPassword()));
        userRepository.save(user);
    }
}
