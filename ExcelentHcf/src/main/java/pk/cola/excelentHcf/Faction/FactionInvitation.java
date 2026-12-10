package pk.cola.excelentHcf.Faction;

import java.time.Instant;
import java.util.UUID;

public final class FactionInvitation {

    private final UUID id;
    private final UUID factionId;
    private final UUID inviterId;
    private final UUID invitedId;
    private final Instant createdAt;
    private final Instant expiresAt;

    public FactionInvitation(
            UUID factionId,
            UUID inviterId,
            UUID invitedId,
            Instant createdAt,
            Instant expiresAt
    ) {
        this.id = UUID.randomUUID();
        this.factionId = factionId;
        this.inviterId = inviterId;
        this.invitedId = invitedId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getFactionId() {
        return factionId;
    }

    public UUID getInviterId() {
        return inviterId;
    }

    public UUID getInvitedId() {
        return invitedId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }
}
