package co.udes.microinternships.infrastructure.web.rest;

import co.udes.microinternships.application.command.CreateRoleCommand;
import co.udes.microinternships.application.command.UpdateRoleCommand;
import co.udes.microinternships.domain.exception.RoleNotFoundException;
import co.udes.microinternships.domain.port.in.role.CreateRoleUseCase;
import co.udes.microinternships.domain.port.in.role.DeleteRoleUseCase;
import co.udes.microinternships.domain.port.in.role.GetRolesQuery;
import co.udes.microinternships.domain.port.in.role.UpdateRoleUseCase;
import co.udes.microinternships.shared.dto.CreateRoleRequest;
import co.udes.microinternships.shared.dto.RoleDto;
import co.udes.microinternships.shared.mapper.RoleMapper;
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
@RequestMapping("/api/roles")
@Tag(name = "Roles", description = "Gestión de roles (requiere ADMIN)")
@PreAuthorize("hasRole('ADMIN')")
public class RoleRestController {

    private final GetRolesQuery getRoles;
    private final CreateRoleUseCase createRole;
    private final UpdateRoleUseCase updateRole;
    private final DeleteRoleUseCase deleteRole;
    private final RoleMapper roleMapper;

    public RoleRestController(GetRolesQuery getRoles, CreateRoleUseCase createRole,
                              UpdateRoleUseCase updateRole, DeleteRoleUseCase deleteRole,
                              RoleMapper roleMapper) {
        this.getRoles = getRoles;
        this.createRole = createRole;
        this.updateRole = updateRole;
        this.deleteRole = deleteRole;
        this.roleMapper = roleMapper;
    }

    @GetMapping
    @Operation(summary = "Listar todos los roles")
    public List<RoleDto> list(@RequestParam(value = "q", required = false) String q) {
        var roles = (q == null || q.isBlank()) ? getRoles.all() : getRoles.search(q);
        return roles.stream().map(roleMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public RoleDto byId(@PathVariable UUID id) {
        return roleMapper.toDto(getRoles.byId(id).orElseThrow(() -> new RoleNotFoundException(id.toString())));
    }

    @PostMapping
    @Operation(summary = "Crear un rol")
    public ResponseEntity<RoleDto> create(@Valid @RequestBody CreateRoleRequest req) {
        var role = createRole.execute(new CreateRoleCommand(req.getName(), req.getDescription()));
        return ResponseEntity.created(URI.create("/api/roles/" + role.getId()))
                .body(roleMapper.toDto(role));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un rol")
    public RoleDto update(@PathVariable UUID id, @Valid @RequestBody CreateRoleRequest req) {
        var role = updateRole.execute(new UpdateRoleCommand(id, req.getName(), req.getDescription()));
        return roleMapper.toDto(role);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un rol")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteRole.execute(id);
        return ResponseEntity.noContent().build();
    }
}
