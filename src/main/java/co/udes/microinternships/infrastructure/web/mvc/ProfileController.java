package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.application.command.ChangePasswordCommand;
import co.udes.microinternships.application.command.UpdateProfileCommand;
import co.udes.microinternships.domain.exception.DomainException;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.profile.ChangePasswordUseCase;
import co.udes.microinternships.domain.port.in.profile.UpdateProfileUseCase;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.shared.dto.ChangePasswordRequest;
import co.udes.microinternships.shared.dto.UpdateProfileRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UpdateProfileUseCase updateProfile;
    private final ChangePasswordUseCase changePassword;
    private final UserRepositoryPort userRepository;

    public ProfileController(UpdateProfileUseCase updateProfile,
                             ChangePasswordUseCase changePassword,
                             UserRepositoryPort userRepository) {
        this.updateProfile = updateProfile;
        this.changePassword = changePassword;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String profile(Authentication auth, Model model) {
        User current = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        if (!model.containsAttribute("profileRequest")) {
            UpdateProfileRequest req = new UpdateProfileRequest();
            req.setFirstName(current.getName().firstName());
            req.setLastName(current.getName().lastName());
            req.setEmail(current.getEmail().value());
            model.addAttribute("profileRequest", req);
        }
        if (!model.containsAttribute("passwordRequest")) {
            model.addAttribute("passwordRequest", new ChangePasswordRequest());
        }
        return "profile/index";
    }

    @PostMapping
    public String updateProfile(Authentication auth,
                                @Valid @ModelAttribute("profileRequest") UpdateProfileRequest req,
                                BindingResult binding,
                                Model model,
                                RedirectAttributes flash) {
        if (binding.hasErrors()) {
            model.addAttribute("passwordRequest", new ChangePasswordRequest());
            return "profile/index";
        }
        User current = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        try {
            updateProfile.execute(new UpdateProfileCommand(
                    current.getId(), req.getFirstName(), req.getLastName(), req.getEmail()));
            flash.addFlashAttribute("successMessage", "Perfil actualizado correctamente");
        } catch (DomainException ex) {
            binding.reject("profile.error", ex.getMessage());
            model.addAttribute("passwordRequest", new ChangePasswordRequest());
            return "profile/index";
        }
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePwd(Authentication auth,
                            @Valid @ModelAttribute("passwordRequest") ChangePasswordRequest req,
                            BindingResult binding,
                            Model model,
                            RedirectAttributes flash) {
        if (!req.getNewPassword().equals(req.getConfirmNewPassword())) {
            binding.rejectValue("confirmNewPassword", "password.mismatch",
                    "Las contraseñas no coinciden");
        }
        User current = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        if (binding.hasErrors()) {
            UpdateProfileRequest pr = new UpdateProfileRequest();
            pr.setFirstName(current.getName().firstName());
            pr.setLastName(current.getName().lastName());
            pr.setEmail(current.getEmail().value());
            model.addAttribute("profileRequest", pr);
            return "profile/index";
        }
        try {
            changePassword.execute(new ChangePasswordCommand(
                    current.getId(), req.getCurrentPassword(), req.getNewPassword()));
            flash.addFlashAttribute("successMessage", "Contraseña actualizada correctamente");
        } catch (DomainException ex) {
            binding.reject("password.error", ex.getMessage());
            UpdateProfileRequest pr = new UpdateProfileRequest();
            pr.setFirstName(current.getName().firstName());
            pr.setLastName(current.getName().lastName());
            pr.setEmail(current.getEmail().value());
            model.addAttribute("profileRequest", pr);
            return "profile/index";
        }
        return "redirect:/profile";
    }
}
