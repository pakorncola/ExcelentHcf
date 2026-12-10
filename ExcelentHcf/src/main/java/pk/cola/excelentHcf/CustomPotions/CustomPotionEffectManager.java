package pk.cola.excelentHcf.CustomPotions;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.logging.Level;

public final class CustomPotionEffectManager {

    private final JavaPlugin plugin;

    private final Map<NamespacedKey, CustomPotionEffectType> registeredTypes =
            new HashMap<>();

    private final Map<UUID, Map<NamespacedKey, ActiveCustomPotionEffect>>
            activeEffects = new HashMap<>();

    private BukkitTask ticker;
    private boolean shuttingDown;

    public CustomPotionEffectManager(JavaPlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }
    public Set<NamespacedKey> getRegisteredKeys() {
        requireMainThread();
        // Set.copyOf crea una copia inmutable para proteger el mapa original
        return Set.copyOf(registeredTypes.keySet());
    }

    public void start() {
        requireMainThread();

        if (ticker != null) {
            return;
        }

        shuttingDown = false;
        ticker = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::tick,
                1L,
                1L
        );
    }

    public void register(CustomPotionEffectType type) {
        requireMainThread();
        Objects.requireNonNull(type, "type");

        CustomPotionEffectType previous =
                registeredTypes.putIfAbsent(type.getKey(), type);

        if (previous != null) {
            throw new IllegalArgumentException(
                    "Custom effect already registered: " + type.getKey()
            );
        }
    }

    public boolean isRegistered(NamespacedKey key) {
        return registeredTypes.containsKey(key);
    }

    public CustomPotionEffectType getType(NamespacedKey key) {
        return registeredTypes.get(key);
    }

    /**
     * Aplica un efecto o refresca el ya existente.
     *
     * amplifier: 0 = nivel I, 1 = nivel II, etc.
     * durationTicks: duración de esta aplicación.
     */
    public ActiveCustomPotionEffect apply(
            Player player,
            NamespacedKey key,
            int amplifier,
            int durationTicks
    ) {
        requireMainThread();
        Objects.requireNonNull(player, "player");

        if (shuttingDown) {
            throw new IllegalStateException("Effect manager is shutting down");
        }

        if (amplifier < 0) {
            throw new IllegalArgumentException(
                    "amplifier cannot be negative"
            );
        }

        if (durationTicks <= 0) {
            throw new IllegalArgumentException(
                    "durationTicks must be greater than 0"
            );
        }

        CustomPotionEffectType type = registeredTypes.get(key);

        if (type == null) {
            throw new IllegalArgumentException(
                    "Unregistered custom effect: " + key
            );
        }

        UUID playerId = player.getUniqueId();

        Map<NamespacedKey, ActiveCustomPotionEffect> playerEffects =
                activeEffects.computeIfAbsent(
                        playerId,
                        ignored -> new HashMap<>()
                );

        ActiveCustomPotionEffect current = playerEffects.get(key);

        if (current != null) {
            current.refresh(amplifier, durationTicks);
            invoke(
                    type,
                    "onRefresh",
                    () -> type.getHandler().onRefresh(current)
            );
            return current;
        }

        ActiveCustomPotionEffect created = new ActiveCustomPotionEffect(
                playerId,
                type,
                amplifier,
                durationTicks
        );

        playerEffects.put(key, created);

        invoke(
                type,
                "onApply",
                () -> type.getHandler().onApply(created)
        );

        return created;
    }

    public boolean hasEffect(UUID playerId, NamespacedKey key) {
        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(playerId);

        return effects != null && effects.containsKey(key);
    }

    public ActiveCustomPotionEffect getEffect(
            UUID playerId,
            NamespacedKey key
    ) {
        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(playerId);

        return effects == null ? null : effects.get(key);
    }

    public List<ActiveCustomPotionEffect> getEffects(UUID playerId) {
        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(playerId);

        return effects == null
                ? List.of()
                : List.copyOf(effects.values());
    }

    public boolean remove(
            UUID playerId,
            NamespacedKey key,
            CustomPotionEffectHandler.RemovalReason reason
    ) {
        requireMainThread();

        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(playerId);

        if (effects == null) {
            return false;
        }

        ActiveCustomPotionEffect effect = effects.remove(key);

        if (effect == null) {
            return false;
        }

        removeEmptyPlayerEntry(playerId, effects);

        invoke(
                effect.getType(),
                "onRemove",
                () -> effect.getType().getHandler().onRemove(effect, reason)
        );

        return true;
    }

    /**
     * Elimina todos los efectos del jugador.
     * Se usa, por ejemplo, al desconectarse.
     */
    public void removeAll(
            UUID playerId,
            CustomPotionEffectHandler.RemovalReason reason
    ) {
        requireMainThread();

        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.remove(playerId);

        if (effects == null || effects.isEmpty()) {
            return;
        }

        // Primero se quitan del estado activo; los callbacks no pueden
        // hacer que estos efectos vuelvan a procesarse en el ticker.
        List<ActiveCustomPotionEffect> snapshot =
                new ArrayList<>(effects.values());

        for (ActiveCustomPotionEffect effect : snapshot) {
            invoke(
                    effect.getType(),
                    "onRemove",
                    () -> effect.getType().getHandler()
                            .onRemove(effect, reason)
            );
        }
    }

    private void tick() {
        requireMainThread();

        if (shuttingDown) {
            return;
        }

        // Snapshot para permitir que los callbacks apliquen o eliminen
        // efectos sin modificar el mapa que estamos recorriendo.
        List<ActiveCustomPotionEffect> snapshot = activeEffects.values()
                .stream()
                .flatMap(map -> map.values().stream())
                .toList();

        for (ActiveCustomPotionEffect effect : snapshot) {
            UUID playerId = effect.getPlayerId();
            NamespacedKey key = effect.getType().getKey();

            if (!isCurrentInstance(effect)) {
                continue;
            }

            Player player = Bukkit.getPlayer(playerId);

            // La desconexión normalmente la gestiona PlayerQuitEvent.
            // Esta comprobación evita procesar instancias sin jugador.
            if (player == null || !player.isOnline()) {
                removeAll(
                        playerId,
                        CustomPotionEffectHandler.RemovalReason.DISCONNECT
                );
                continue;
            }

            effect.advanceOneTick();

            invoke(
                    effect.getType(),
                    "onTick",
                    () -> effect.getType().getHandler().onTick(effect)
            );

            // Un callback puede haber eliminado o refrescado la instancia.
            if (!isCurrentInstance(effect)) {
                continue;
            }

            if (effect.isExpired()) {
                expire(effect);
                continue;
            }

            if (effect.isIntervalDue()) {
                invoke(
                        effect.getType(),
                        "onInterval",
                        () -> effect.getType().getHandler().onInterval(effect)
                );
            }

            // Evita conservar referencias a instancias sustituidas
            // durante el callback de intervalo.
            if (!isCurrentInstance(effect)) {
                continue;
            }
        }
    }

    private void expire(ActiveCustomPotionEffect effect) {
        UUID playerId = effect.getPlayerId();
        NamespacedKey key = effect.getType().getKey();

        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(playerId);

        if (effects == null || effects.get(key) != effect) {
            return;
        }

        effects.remove(key);
        removeEmptyPlayerEntry(playerId, effects);

        invoke(
                effect.getType(),
                "onExpire",
                () -> effect.getType().getHandler().onExpire(effect)
        );
    }

    private boolean isCurrentInstance(ActiveCustomPotionEffect effect) {
        Map<NamespacedKey, ActiveCustomPotionEffect> effects =
                activeEffects.get(effect.getPlayerId());

        return effects != null
                && effects.get(effect.getType().getKey()) == effect;
    }

    private void removeEmptyPlayerEntry(
            UUID playerId,
            Map<NamespacedKey, ActiveCustomPotionEffect> effects
    ) {
        if (effects.isEmpty()) {
            activeEffects.remove(playerId, effects);
        }
    }

    private void invoke(
            CustomPotionEffectType type,
            String callbackName,
            Runnable callback
    ) {
        try {
            callback.run();
        } catch (Exception exception) {
            plugin.getLogger().log(
                    Level.SEVERE,
                    "Error in custom potion effect " + type.getKey()
                            + ", callback " + callbackName,
                    exception
            );
        }
    }

    private void requireMainThread() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException(
                    "CustomPotionEffectManager must be accessed "
                            + "from the server main thread"
            );
        }
    }

    public void shutdown() {
        requireMainThread();

        if (shuttingDown) {
            return;
        }

        shuttingDown = true;

        if (ticker != null) {
            ticker.cancel();
            ticker = null;
        }

        List<UUID> playerIds = new ArrayList<>(activeEffects.keySet());

        for (UUID playerId : playerIds) {
            removeAll(
                    playerId,
                    CustomPotionEffectHandler.RemovalReason.SHUTDOWN
            );
        }

        registeredTypes.clear();
    }
}
