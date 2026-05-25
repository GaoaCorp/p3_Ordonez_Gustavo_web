package co.udes.microinternships.shared.mapper;

import co.udes.microinternships.domain.model.role.Permission;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.shared.dto.RoleDto;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RoleMapper {

    public RoleDto toDto(Role r) {
        return new RoleDto(
                r.getId(),
                r.getName(),
                r.getDescription(),
                r.getPermissions().stream().map(Permission::code).collect(Collectors.toSet())
        );
    }
}
