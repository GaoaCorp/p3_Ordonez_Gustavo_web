package co.udes.microinternships.shared.dto;

import co.udes.microinternships.domain.model.user.UserStatus;
import co.udes.microinternships.domain.model.user.UserType;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/** DTO de salida para representar un usuario sin exponer entidades JPA. */
public record UserDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        UserStatus status,
        UserType type,
        Set<String> roleNames,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt
) {}
