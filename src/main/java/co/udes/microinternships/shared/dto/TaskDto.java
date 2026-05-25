package co.udes.microinternships.shared.dto;

import co.udes.microinternships.domain.model.task.Category;
import co.udes.microinternships.domain.model.task.Modality;
import co.udes.microinternships.domain.model.task.TaskStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record TaskDto(
        UUID id, String title, String description, Category category,
        BigDecimal budget, String currency, LocalDate deadline,
        Modality modality, TaskStatus status, UUID publisherId,
        LocalDateTime publicationDate
) {}
