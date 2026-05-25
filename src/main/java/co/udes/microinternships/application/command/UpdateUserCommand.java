package co.udes.microinternships.application.command;

import java.util.Set;
import java.util.UUID;

/** Comando para actualizar datos de un usuario. */
public record UpdateUserCommand(
        UUID userId,
        String firstName,
        String lastName,
        String email,
        String rawPasswordOrNull, // null = no cambiar
        Set<String> roleNames) {}
