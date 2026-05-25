package co.udes.microinternships.domain.model.badge;

import java.util.Objects;
import java.util.UUID;

/** Insignia del portafolio del estudiante. */
public class Badge {

    private UUID id;
    private String name;
    private String description;
    private String icon;

    public Badge(UUID id, String name, String description, String icon) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.description = description;
        this.icon = icon;
    }

    public static Badge of(String name, String description, String icon) {
        return new Badge(null, name, description, icon);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
}
