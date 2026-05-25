package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.application.command.UpdateUserCommand;
import co.udes.microinternships.domain.exception.NotFoundException;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.model.user.UserType;
import co.udes.microinternships.domain.port.in.role.GetRolesQuery;
import co.udes.microinternships.domain.port.in.user.DeleteUserUseCase;
import co.udes.microinternships.domain.port.in.user.GetUsersQuery;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.domain.port.in.user.UpdateUserUseCase;
import co.udes.microinternships.shared.dto.CreateUserRequest;
import co.udes.microinternships.shared.dto.UpdateUserRequest;
import co.udes.microinternships.shared.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Gestión de usuarios para administradores (vista web).
 */
@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final GetUsersQuery getUsers;
    private final RegisterUserUseCase registerUser;
    private final UpdateUserUseCase updateUser;
    private final DeleteUserUseCase deleteUser;
    private final GetRolesQuery getRoles;
    private final UserMapper userMapper;

    public UserController(GetUsersQuery getUsers,
                          RegisterUserUseCase registerUser,
                          UpdateUserUseCase updateUser,
                          DeleteUserUseCase deleteUser,
                          GetRolesQuery getRoles,
                          UserMapper userMapper) {
        this.getUsers = getUsers;
        this.registerUser = registerUser;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
        this.getRoles = getRoles;
        this.userMapper = userMapper;
    }

    @GetMapping
    public String list(@RequestParam(value = "q", required = false) String q, Model model) {
        var users = (q == null || q.isBlank()) ? getUsers.all() : getUsers.search(q);
        model.addAttribute("users", users.stream().map(userMapper::toDto).toList());
        model.addAttribute("q", q == null ? "" : q);
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("userRequest")) {
            model.addAttribute("userRequest", new CreateUserRequest());
        }
        model.addAttribute("allRoles", getRoles.all());
        model.addAttribute("userTypes", UserType.values());
        return "users/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("userRequest") CreateUserRequest req,
                         BindingResult binding, Model model, RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("allRoles", getRoles.all());
            model.addAttribute("userTypes", UserType.values());
            return "users/form";
        }
        try {
            User created = registerUser.execute(new RegisterUserCommand(
                    req.getFirstName(), req.getLastName(),
                    req.getEmail(), req.getPassword(), req.getType()));

            if (req.getRoleNames() != null && !req.getRoleNames().isEmpty()) {
                updateUser.execute(new UpdateUserCommand(
                        created.getId(), req.getFirstName(), req.getLastName(),
                        req.getEmail(), null, req.getRoleNames()));
            }
            flash.addFlashAttribute("successMessage", "Usuario creado correctamente");
        } catch (RuntimeException ex) {
            binding.reject("user.create.error", ex.getMessage());
            model.addAttribute("allRoles", getRoles.all());
            model.addAttribute("userTypes", UserType.values());
            return "users/form";
        }
        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") UUID id, Model model, RedirectAttributes flash) {
        User user = getUsers.byId(id).orElse(null);
        if (user == null) {
            flash.addFlashAttribute("errorMessage", "Usuario no encontrado");
            return "redirect:/users";
        }
        UpdateUserRequest req = new UpdateUserRequest();
        req.setFirstName(user.getName().firstName());
        req.setLastName(user.getName().lastName());
        req.setEmail(user.getEmail().value());
        req.setRoleNames(user.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet()));
        model.addAttribute("userRequest", req);
        model.addAttribute("userId", id);
        model.addAttribute("allRoles", getRoles.all());
        model.addAttribute("editing", true);
        return "users/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") UUID id,
                         @Valid @ModelAttribute("userRequest") UpdateUserRequest req,
                         BindingResult binding, Model model, RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("userId", id);
            model.addAttribute("allRoles", getRoles.all());
            model.addAttribute("editing", true);
            return "users/form";
        }
        try {
            String pwd = (req.getPassword() != null && !req.getPassword().isBlank())
                    ? req.getPassword() : null;
            updateUser.execute(new UpdateUserCommand(
                    id, req.getFirstName(), req.getLastName(),
                    req.getEmail(), pwd, req.getRoleNames()));
            flash.addFlashAttribute("successMessage", "Usuario actualizado correctamente");
        } catch (NotFoundException nf) {
            flash.addFlashAttribute("errorMessage", nf.getMessage());
        } catch (RuntimeException ex) {
            binding.reject("user.update.error", ex.getMessage());
            model.addAttribute("userId", id);
            model.addAttribute("allRoles", getRoles.all());
            model.addAttribute("editing", true);
            return "users/form";
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") UUID id, RedirectAttributes flash) {
        try {
            deleteUser.execute(id);
            flash.addFlashAttribute("successMessage", "Usuario eliminado");
        } catch (NotFoundException nf) {
            flash.addFlashAttribute("errorMessage", nf.getMessage());
        }
        return "redirect:/users";
    }
}
