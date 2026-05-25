package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.domain.port.in.user.GetUsersQuery;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Dashboard de inicio: muestra un resumen rápido según el rol del usuario.
 * Los admins ven el resumen de usuarios; los demás un dashboard simple.
 */
@Controller
public class HomeController {

    private final UserRepositoryPort userRepository;
    private final GetUsersQuery getUsers;

    public HomeController(UserRepositoryPort userRepository, GetUsersQuery getUsers) {
        this.userRepository = userRepository;
        this.getUsers = getUsers;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("totalUsers", userRepository.count());
        return "home";
    }
}
