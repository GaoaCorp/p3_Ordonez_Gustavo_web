package co.udes.microinternships.infrastructure.web.rest;

import co.udes.microinternships.domain.port.in.notification.GetNotificationsQuery;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.shared.dto.NotificationDto;
import co.udes.microinternships.shared.mapper.NotificationMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Notificaciones del usuario autenticado")
public class NotificationRestController {

    private final GetNotificationsQuery getNotifications;
    private final UserRepositoryPort userRepository;
    private final NotificationMapper notificationMapper;

    public NotificationRestController(GetNotificationsQuery getNotifications,
                                      UserRepositoryPort userRepository,
                                      NotificationMapper notificationMapper) {
        this.getNotifications = getNotifications;
        this.userRepository = userRepository;
        this.notificationMapper = notificationMapper;
    }

    @GetMapping
    @Operation(summary = "Listar notificaciones del usuario actual")
    public List<NotificationDto> myNotifications(Authentication auth) {
        var user = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        return getNotifications.ofUser(user.getId()).stream()
                .map(notificationMapper::toDto).toList();
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Cantidad de notificaciones no leídas")
    public Map<String, Long> unreadCount(Authentication auth) {
        var user = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        return Map.of("count", getNotifications.unreadCount(user.getId()));
    }

    @PostMapping("/mark-all-read")
    @Operation(summary = "Marca todas las notificaciones como leídas")
    public Map<String, Integer> markAllRead(Authentication auth) {
        var user = userRepository.findByEmail(Email.of(auth.getName())).orElseThrow();
        return Map.of("updated", getNotifications.markAllAsRead(user.getId()));
    }
}
