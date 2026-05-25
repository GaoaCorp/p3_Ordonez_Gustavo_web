package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.message.Message;

import java.util.List;
import java.util.UUID;

public interface MessageRepositoryPort {
    Message save(Message m);
    List<Message> findByTask(UUID taskId);
}
