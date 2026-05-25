package co.udes.microinternships.infrastructure.web.mvc;

import co.udes.microinternships.domain.port.in.notification.GetNotificationsQuery;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.shared.mapper.NotificationMapper;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final GetNotificationsQuery getNotifications;
    private final UserRepositoryPort userRepository;
    private final NotificationMapper notificationMapper;

    public NotificationController(GetNotificationsQuery getNotifications,
                                  UserRepositoryPort userRepository,
                                  NotificationMapper notificationMapper) {
        this.getNotifications = getNotifications;
        this.userRepository = userRepository;
        this.notificationMapper = notificationMapper;
    }

    @GetMapping
    public String list(Authentication auth, Model model) {
        var user = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        var notifications = getNotifications.ofUser(user.getId()).stream()
                .map(notificationMapper::toDto).toList();
        model.addAttribute("notifications", notifications);
        return "notifications/list";
    }

    @PostMapping("/mark-all-read")
    public String markAllAsRead(Authentication auth, RedirectAttributes flash) {
        var user = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        int n = getNotifications.markAllAsRead(user.getId());
        flash.addFlashAttribute("successMessage", "Marcadas como leídas: " + n);
        return "redirect:/notifications";
    }
}
