package co.udes.microinternships.infrastructure.web.advice;

import co.udes.microinternships.domain.port.in.notification.GetNotificationsQuery;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Inyecta atributos comunes (usuario actual, conteo de no leídas) en
 * TODAS las vistas Thymeleaf — así el navbar puede mostrar el nombre
 * y el badge de notificaciones sin que cada controller los repita.
 */
@ControllerAdvice(basePackages = "co.udes.microinternships.infrastructure.web.mvc")
public class GlobalModelAttributeAdvice {

    private final UserRepositoryPort userRepository;
    private final GetNotificationsQuery getNotifications;

    public GlobalModelAttributeAdvice(UserRepositoryPort userRepository,
                                      GetNotificationsQuery getNotifications) {
        this.userRepository = userRepository;
        this.getNotifications = getNotifications;
    }

    @ModelAttribute("currentUser")
    public Object currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        try {
            return userRepository.findByEmail(Email.of(auth.getName()))
                    .map(u -> {
                        return new CurrentUserView(
                                u.getId().toString(),
                                u.getName().firstName(),
                                u.getName().lastName(),
                                u.getEmail().value(),
                                u.getName().fullName()
                        );
                    }).orElse(null);
        } catch (Exception ex) {
            return null;
        }
    }

    @ModelAttribute("unreadNotifications")
    public long unreadCount(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return 0;
        }
        try {
            return userRepository.findByEmail(Email.of(auth.getName()))
                    .map(u -> getNotifications.unreadCount(u.getId()))
                    .orElse(0L);
        } catch (Exception ex) {
            return 0;
        }
    }

    /** Vista plana del usuario actual para Thymeleaf. */
    public record CurrentUserView(String id, String firstName, String lastName, String email, String fullName) {}
}
