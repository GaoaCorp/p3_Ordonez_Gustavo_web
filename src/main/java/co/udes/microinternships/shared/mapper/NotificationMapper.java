package co.udes.microinternships.shared.mapper;

import co.udes.microinternships.domain.model.notification.Notification;
import co.udes.microinternships.shared.dto.NotificationDto;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(), n.getUserId(), n.getType(),
                n.getTitle(), n.getMessage(), n.getLink(),
                n.isRead(), n.getSentAt()
        );
    }
}
