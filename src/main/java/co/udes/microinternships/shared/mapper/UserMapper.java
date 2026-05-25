package co.udes.microinternships.shared.mapper;

import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.shared.dto.UserDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/** Mapea entre el dominio User y los DTOs expuestos a la web. */
@Component
public class UserMapper {

    public UserDto toDto(User u) {
        return new UserDto(
                u.getId(),
                u.getName().firstName(),
                u.getName().lastName(),
                u.getEmail().value(),
                u.getStatus(),
                u.getType(),
                u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()),
                u.getLastLoginAt(),
                u.getCreatedAt()
        );
    }
}
