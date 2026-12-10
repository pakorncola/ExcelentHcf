package pk.cola.excelentHcf.CustomPotions;

import org.bukkit.entity.Player;

import java.util.UUID;

public final class ActiveCustomPotionEffect {

    private final UUID playerId;
    private final CustomPotionEffectType type;

    private int amplifier;
    private int remainingTicks;
    private int elapsedTicks;

    ActiveCustomPotionEffect(
            UUID playerId,
            CustomPotionEffectType type,
            int amplifier,
            int durationTicks
    ) {
        this.playerId = playerId;
        this.type = type;
        this.amplifier = amplifier;
        this.remainingTicks = durationTicks;
        this.elapsedTicks = 0;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public CustomPotionEffectType getType() {
        return type;
    }

    public int getAmplifier() {
        return amplifier;
    }

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public int getElapsedTicks() {
        return elapsedTicks;
    }

    public Player getPlayer() {
        return org.bukkit.Bukkit.getPlayer(playerId);
    }

    void refresh(int newAmplifier, int durationTicks) {
        this.amplifier = Math.max(this.amplifier, newAmplifier);
        this.remainingTicks = durationTicks;
        this.elapsedTicks = 0;
    }

    void advanceOneTick() {
        elapsedTicks++;
        remainingTicks--;
    }

    boolean isExpired() {
        return remainingTicks <= 0;
    }

    boolean isIntervalDue() {
        int interval = type.getIntervalTicks();

        return interval > 0 && elapsedTicks % interval == 0;
    }
}
