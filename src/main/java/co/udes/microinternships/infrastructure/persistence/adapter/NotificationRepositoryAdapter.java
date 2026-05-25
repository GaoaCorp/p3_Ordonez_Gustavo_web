package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.notification.Notification;
import co.udes.microinternships.domain.port.out.NotificationRepositoryPort;
import co.udes.microinternships.infrastructure.persistence.entity.NotificationJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.NotificationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class NotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final NotificationJpaRepository jpa;

    public NotificationRepositoryAdapter(NotificationJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Notification save(Notification n) {
        NotificationJpaEntity e = n.getId() != null
                ? jpa.findById(n.getId()).orElse(new NotificationJpaEntity())
                : new NotificationJpaEntity();
        e.setUserId(n.getUserId());
        e.setType(n.getType());
        e.setTitle(n.getTitle());
        e.setMessage(n.getMessage());
        e.setLink(n.getLink());
        e.setRead(n.isRead());
        if (e.getSentAt() == null) e.setSentAt(n.getSentAt());
        return toDomain(jpa.save(e));
    }

    @Override
    public Optional<Notification> findById(UUID id) { return jpa.findById(id).map(this::toDomain); }

    @Override
    public List<Notification> findByUser(UUID u) {
        return jpa.findByUserIdOrderBySentAtDesc(u).stream().map(this::toDomain).toList();
    }

    @Override
    public long countUnreadByUser(UUID u) { return jpa.countByUserIdAndReadIsFalse(u); }

    @Override
    public int markAllAsReadForUser(UUID u) { return jpa.markAllAsReadForUser(u); }

    private Notification toDomain(NotificationJpaEntity e) {
        return new Notification(e.getId(), e.getUserId(), e.getType(),
                e.getTitle(), e.getMessage(), e.getLink(), e.isRead(), e.getSentAt());
    }
}
