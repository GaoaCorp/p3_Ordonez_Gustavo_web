package co.udes.microinternships.infrastructure.web.rest;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.domain.model.user.UserType;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.shared.dto.RegisterRequest;
import co.udes.microinternships.shared.dto.UserDto;
import co.udes.microinternships.shared.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Registro público de usuarios")
public class AuthRestController {

    private final RegisterUserUseCase registerUser;
    private final UserMapper userMapper;

    public AuthRestController(RegisterUserUseCase registerUser, UserMapper userMapper) {
        this.registerUser = registerUser;
        this.userMapper = userMapper;
    }

    @PostMapping("/register")
    @Operation(summary = "Registra un nuevo usuario público (STUDENT por defecto)")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest req) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            return ResponseEntity.badRequest().build();
        }
        UserType type = req.getType() != null ? req.getType() : UserType.STUDENT;
        var user = registerUser.execute(new RegisterUserCommand(
                req.getFirstName(), req.getLastName(),
                req.getEmail(), req.getPassword(), type));
        return ResponseEntity.status(201).body(userMapper.toDto(user));
    }
}
