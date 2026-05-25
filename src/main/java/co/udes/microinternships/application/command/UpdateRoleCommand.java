package co.udes.microinternships.application.command;

import java.util.UUID;

public record UpdateRoleCommand(UUID roleId, String name, String description) {}
