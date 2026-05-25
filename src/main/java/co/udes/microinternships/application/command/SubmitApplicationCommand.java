package co.udes.microinternships.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public record SubmitApplicationCommand(
        UUID taskId,
        UUID studentId,
        String message,
        BigDecimal economicProposal) {}
