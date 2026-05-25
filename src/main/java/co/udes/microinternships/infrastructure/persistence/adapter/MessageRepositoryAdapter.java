package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.message.Message;
import co.udes.microinternships.domain.port.out.MessageRepositoryPort;
import co.udes.microinternships.infrastructure.persistence.entity.MessageJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.MessageJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class MessageRepositoryAdapter implements MessageRepositoryPort {

    private final MessageJpaRepository jpa;

    public MessageRepositoryAdapter(MessageJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Message save(Message m) {
        MessageJpaEntity e = m.getId() != null
                ? jpa.findById(m.getId()).orElse(new MessageJpaEntity())
                : new MessageJpaEntity();
        e.setTaskId(m.getTaskId());
        e.setSenderId(m.getSenderId());
        e.setContent(m.getContent());
        e.setAttachment(m.getAttachment());
        e.setRead(m.isRead());
        if (e.getSentAt() == null) e.setSentAt(m.getSentAt());
        return toDomain(jpa.save(e));
    }

    @Override
    public List<Message> findByTask(UUID t) {
        return jpa.findByTaskIdOrderBySentAtAsc(t).stream().map(this::toDomain).toList();
    }

    private Message toDomain(MessageJpaEntity e) {
        return new Message(e.getId(), e.getTaskId(), e.getSenderId(),
                e.getContent(), e.getAttachment(), e.isRead(), e.getSentAt());
    }
}
