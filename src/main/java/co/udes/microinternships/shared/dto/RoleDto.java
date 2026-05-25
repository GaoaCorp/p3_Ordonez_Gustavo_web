package co.udes.microinternships.shared.dto;

import java.util.Set;
import java.util.UUID;

public record RoleDto(UUID id, String name, String description, Set<String> permissions) {}
