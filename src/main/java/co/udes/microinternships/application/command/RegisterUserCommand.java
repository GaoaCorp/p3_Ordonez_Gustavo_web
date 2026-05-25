package co.udes.microinternships.application.command;

import co.udes.microinternships.domain.model.user.UserType;

/** Comando para registrar un nuevo usuario. */
public record RegisterUserCommand(
        String firstName,
        String lastName,
        String email,
        String rawPassword,
        UserType type) {}
