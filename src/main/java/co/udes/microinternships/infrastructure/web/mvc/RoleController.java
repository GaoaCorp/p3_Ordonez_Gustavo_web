package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.application.command.CreateRoleCommand;
import co.udes.microinternships.application.command.UpdateRoleCommand;
import co.udes.microinternships.domain.exception.NotFoundException;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.port.in.role.CreateRoleUseCase;
import co.udes.microinternships.domain.port.in.role.DeleteRoleUseCase;
import co.udes.microinternships.domain.port.in.role.GetRolesQuery;
import co.udes.microinternships.domain.port.in.role.UpdateRoleUseCase;
import co.udes.microinternships.shared.dto.CreateRoleRequest;
import co.udes.microinternships.shared.mapper.RoleMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/roles")
@PreAuthorize("hasRole('ADMIN')")
public class RoleController {

    private final GetRolesQuery getRoles;
    private final CreateRoleUseCase createRole;
    private final UpdateRoleUseCase updateRole;
    private final DeleteRoleUseCase deleteRole;
    private final RoleMapper roleMapper;

    public RoleController(GetRolesQuery getRoles, CreateRoleUseCase createRole,
                          UpdateRoleUseCase updateRole, DeleteRoleUseCase deleteRole,
                          RoleMapper roleMapper) {
        this.getRoles = getRoles;
        this.createRole = createRole;
        this.updateRole = updateRole;
        this.deleteRole = deleteRole;
        this.roleMapper = roleMapper;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        var roles = (q == null || q.isBlank()) ? getRoles.all() : getRoles.search(q);
        model.addAttribute("roles", roles.stream().map(roleMapper::toDto).toList());
        model.addAttribute("q", q == null ? "" : q);
        return "roles/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("roleRequest")) {
            model.addAttribute("roleRequest", new CreateRoleRequest());
        }
        return "roles/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("roleRequest") CreateRoleRequest req,
                         BindingResult binding, RedirectAttributes flash) {
        if (binding.hasErrors()) return "roles/form";
        try {
            createRole.execute(new CreateRoleCommand(req.getName(), req.getDescription()));
            flash.addFlashAttribute("successMessage", "Rol creado correctamente");
        } catch (RuntimeException ex) {
            binding.reject("role.create.error", ex.getMessage());
            return "roles/form";
        }
        return "redirect:/roles";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") UUID id, Model model, RedirectAttributes flash) {
        Role role = getRoles.byId(id).orElse(null);
        if (role == null) {
            flash.addFlashAttribute("errorMessage", "Rol no encontrado");
            return "redirect:/roles";
        }
        CreateRoleRequest req = new CreateRoleRequest();
        req.setName(role.getName());
        req.setDescription(role.getDescription());
        model.addAttribute("roleRequest", req);
        model.addAttribute("roleId", id);
        model.addAttribute("editing", true);
        return "roles/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") UUID id,
                         @Valid @ModelAttribute("roleRequest") CreateRoleRequest req,
                         BindingResult binding, Model model, RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("roleId", id);
            model.addAttribute("editing", true);
            return "roles/form";
        }
        try {
            updateRole.execute(new UpdateRoleCommand(id, req.getName(), req.getDescription()));
            flash.addFlashAttribute("successMessage", "Rol actualizado");
        } catch (NotFoundException nf) {
            flash.addFlashAttribute("errorMessage", nf.getMessage());
        }
        return "redirect:/roles";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") UUID id, RedirectAttributes flash) {
        try {
            deleteRole.execute(id);
            flash.addFlashAttribute("successMessage", "Rol eliminado");
        } catch (NotFoundException nf) {
            flash.addFlashAttribute("errorMessage", nf.getMessage());
        }
        return "redirect:/roles";
    }
}
