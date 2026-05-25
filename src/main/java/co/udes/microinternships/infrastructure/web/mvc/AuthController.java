package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.domain.exception.DomainException;
import co.udes.microinternships.domain.model.user.UserType;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.shared.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador del flujo de autenticación (login, registro, recuperación).
 *
 * El POST de /login lo maneja Spring Security; este controlador solo
 * sirve la vista del formulario y el flujo de registro público.
 */
@Controller
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;

    public AuthController(RegisterUserUseCase registerUserUseCase) {
        this.registerUserUseCase = registerUserUseCase;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String submitRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest req,
                                 BindingResult binding,
                                 RedirectAttributes flash) {
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "password.mismatch", "Las contraseñas no coinciden");
        }
        if (binding.hasErrors()) {
            return "auth/register";
        }

        try {
            UserType type = req.getType() != null ? req.getType() : UserType.STUDENT;
            registerUserUseCase.execute(new RegisterUserCommand(
                    req.getFirstName(), req.getLastName(),
                    req.getEmail(), req.getPassword(), type));
        } catch (DomainException ex) {
            binding.reject("register.error", ex.getMessage());
            return "auth/register";
        } catch (IllegalArgumentException ex) {
            binding.reject("register.error", ex.getMessage());
            return "auth/register";
        }

        flash.addFlashAttribute("successMessage",
                "Cuenta creada correctamente. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
        return "auth/forgot-password";
    }
}
