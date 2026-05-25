package co.udes.microinternships.infrastructure.web.rest;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.application.command.UpdateUserCommand;
import co.udes.microinternships.domain.exception.UserNotFoundException;
import co.udes.microinternships.domain.port.in.user.DeleteUserUseCase;
import co.udes.microinternships.domain.port.in.user.GetUsersQuery;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.domain.port.in.user.UpdateUserUseCase;
import co.udes.microinternships.shared.dto.CreateUserRequest;
import co.udes.microinternships.shared.dto.UpdateUserRequest;
import co.udes.microinternships.shared.dto.UserDto;
import co.udes.microinternships.shared.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Gestión de usuarios (requiere ADMIN)")
@PreAuthorize("hasRole('ADMIN')")
public class UserRestController {

    private final GetUsersQuery getUsers;
    private final RegisterUserUseCase registerUser;
    private final UpdateUserUseCase updateUser;
    private final DeleteUserUseCase deleteUser;
    private final UserMapper userMapper;

    public UserRestController(GetUsersQuery getUsers, RegisterUserUseCase registerUser,
                              UpdateUserUseCase updateUser, DeleteUserUseCase deleteUser,
                              UserMapper userMapper) {
        this.getUsers = getUsers;
        this.registerUser = registerUser;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
        this.userMapper = userMapper;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (opcionalmente filtrados)")
    public List<UserDto> list(@RequestParam(value = "q", required = false) String q) {
        var users = (q == null || q.isBlank()) ? getUsers.all() : getUsers.search(q);
        return users.stream().map(userMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario por id")
    public UserDto byId(@PathVariable UUID id) {
        return userMapper.toDto(getUsers.byId(id).orElseThrow(() -> new UserNotFoundException(id)));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo usuario")
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserRequest req) {
        var created = registerUser.execute(new RegisterUserCommand(
                req.getFirstName(), req.getLastName(),
                req.getEmail(), req.getPassword(), req.getType()));
        if (req.getRoleNames() != null && !req.getRoleNames().isEmpty()) {
            created = updateUser.execute(new UpdateUserCommand(
                    created.getId(), req.getFirstName(), req.getLastName(),
                    req.getEmail(), null, req.getRoleNames()));
        }
        return ResponseEntity.created(URI.create("/api/users/" + created.getId()))
                .body(userMapper.toDto(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un usuario")
    public UserDto update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest req) {
        String pwd = (req.getPassword() != null && !req.getPassword().isBlank()) ? req.getPassword() : null;
        return userMapper.toDto(updateUser.execute(new UpdateUserCommand(
                id, req.getFirstName(), req.getLastName(), req.getEmail(), pwd, req.getRoleNames())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteUser.execute(id);
        return ResponseEntity.noContent().build();
    }
}
