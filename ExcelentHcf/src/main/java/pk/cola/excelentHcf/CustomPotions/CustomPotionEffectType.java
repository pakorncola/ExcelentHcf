package pk.cola.excelentHcf.CustomPotions;

import org.bukkit.NamespacedKey;

import java.util.Objects;

public final class CustomPotionEffectType {

    private final NamespacedKey key;
    private final int durationTicks;
    private final int intervalTicks;
    private final CustomPotionEffectHandler handler;

    public CustomPotionEffectType(
            NamespacedKey key,
            int durationTicks,
            int intervalTicks,
            CustomPotionEffectHandler handler
    ) {
        this.key = Objects.requireNonNull(key, "key");
        this.handler = Objects.requireNonNull(handler, "handler");

        if (durationTicks <= 0) {
            throw new IllegalArgumentException(
                    "durationTicks must be greater than 0"
            );
        }

        if (intervalTicks < 0) {
            throw new IllegalArgumentException(
                    "intervalTicks cannot be negative"
            );
        }

        this.durationTicks = durationTicks;
        this.intervalTicks = intervalTicks;
    }

    public NamespacedKey getKey() {
        return key;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    /**
     * 0 desactiva el callback de intervalo.
     */
    public int getIntervalTicks() {
        return intervalTicks;
    }

    public CustomPotionEffectHandler getHandler() {
        return handler;
    }
}