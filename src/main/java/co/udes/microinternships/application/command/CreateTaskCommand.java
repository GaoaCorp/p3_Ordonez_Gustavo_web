package co.udes.microinternships.application.command;

import co.udes.microinternships.domain.model.task.Category;
import co.udes.microinternships.domain.model.task.Modality;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTaskCommand(
        String title,
        String description,
        Category category,
        BigDecimal budget,
        LocalDate deadline,
        Modality modality,
        UUID publisherId) {}
