package co.udes.microinternships.domain.model.portfolio;

import co.udes.microinternships.domain.vo.Money;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Portafolio público del estudiante. */
public class Portfolio {

    private UUID id;
    private UUID studentId;
    private int completedTasks;
    private Money totalEarned;
    private String publicUrl;
    private final Set<UUID> badgeIds;

    public Portfolio(UUID id, UUID studentId, int completedTasks, Money totalEarned,
                     String publicUrl, Set<UUID> badgeIds) {
        this.id = id;
        this.studentId = Objects.requireNonNull(studentId);
        if (completedTasks < 0) throw new IllegalArgumentException("completedTasks no puede ser negativo");
        this.completedTasks = completedTasks;
        this.totalEarned = totalEarned == null ? Money.zero() : totalEarned;
        this.publicUrl = publicUrl;
        this.badgeIds = badgeIds == null ? new HashSet<>() : new HashSet<>(badgeIds);
    }

    public static Portfolio forStudent(UUID studentId) {
        return new Portfolio(null, studentId, 0, Money.zero(), null, new HashSet<>());
    }

    public void registerCompletedTask(Money earned) {
        this.completedTasks++;
        this.totalEarned = this.totalEarned.plus(earned);
    }

    public void addBadge(UUID badgeId) { this.badgeIds.add(badgeId); }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStudentId() { return studentId; }
    public int getCompletedTasks() { return completedTasks; }
    public Money getTotalEarned() { return totalEarned; }
    public String getPublicUrl() { return publicUrl; }
    public Set<UUID> getBadgeIds() { return new HashSet<>(badgeIds); }
}
