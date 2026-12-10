package pk.cola.excelentHcf.scheduler;


import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import pk.cola.excelentHcf.Memory.PlayerClassMemory;

import java.util.*;

/*public final class RogueStealthAbility implements Listener {

    private static final int REQUIRED_TICKS = 100; // 5 segundos
    private static final int CHECK_INTERVAL_TICKS = 20; // 1 segundo
    private static final double DETECTION_RADIUS = 5.0;
    private static final int INFINITE_DURATION = Integer.MAX_VALUE;

    private final JavaPlugin plugin;


    // Tiempo consecutivo que cada jugador lleva cumpliendo las condiciones.
    private final Map<UUID, Integer> eligibleTicks = new HashMap<>();

    // Jugadores a los que esta habilidad aplicó invisibilidad.
    private final Set<UUID> abilityInvisibility = new HashSet<>();

    private BukkitTask task;

    public RogueStealthAbility(
            JavaPlugin plugin

    ) {
        this.plugin = plugin;

    }

    public void start() {
        if (task != null) {
            return;
        }

        task = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::checkPlayers,
                CHECK_INTERVAL_TICKS,
                CHECK_INTERVAL_TICKS
        );
    }

    private void checkPlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();

            boolean eligible =
                    "diamond".equalsIgnoreCase(
                            PlayerClassMemory.instance().getMemberClassPlayer(player)
                                    .get().getClassId())
                            && !isInCombat(player)
                            && !hasNearbyPlayer(player);

            if (!eligible) {
                eligibleTicks.remove(playerId);
                removeAbilityInvisibility(player);
                continue;
            }

            int ticks = eligibleTicks.merge(
                    playerId,
                    CHECK_INTERVAL_TICKS,
                    Integer::sum
            );

            if (ticks >= REQUIRED_TICKS) {
                applyAbilityInvisibility(player);
            }
        }
    }

    private boolean isInCombat(Player player) {
        CombatPlayer combatPlayer = CombatPlayer.get(player);

        // Si PvPManager no devuelve un perfil, no activar el sigilo.
        return combatPlayer == null || combatPlayer.isInCombat();
    }

    private boolean hasNearbyPlayer(Player player) {
        double radiusSquared = DETECTION_RADIUS * DETECTION_RADIUS;

        for (Player other : player.getWorld().getPlayers()) {
            if (other.equals(player)) {
                continue;
            }

            if (other.getGameMode().equals(
                    org.bukkit.GameMode.SPECTATOR
            )) {
                continue;
            }

            if (other.getLocation().distanceSquared(
                    player.getLocation()
            ) <= radiusSquared) {
                return true;
            }
        }

        return false;
    }

    private void applyAbilityInvisibility(Player player) {
        UUID playerId = player.getUniqueId();

        if (abilityInvisibility.contains(playerId)) {
            return;
        }

        // No sobrescribir una invisibilidad aplicada por otro sistema.
        if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            return;
        }

        boolean applied = player.addPotionEffect(
                new PotionEffect(
                        PotionEffectType.INVISIBILITY,
                        INFINITE_DURATION,
                        0,
                        false,
                        false,
                        false
                )
        );

        if (applied) {
            abilityInvisibility.add(playerId);
        }
    }

    private void removeAbilityInvisibility(Player player) {
        UUID playerId = player.getUniqueId();

        if (abilityInvisibility.remove(playerId)) {
            player.removePotionEffect(PotionEffectType.INVISIBILITY);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID playerId = event.getPlayer().getUniqueId();

        eligibleTicks.remove(playerId);
        removeAbilityInvisibility(event.getPlayer());
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        for (UUID playerId : new HashSet<>(abilityInvisibility)) {
            Player player = Bukkit.getPlayer(playerId);

            if (player != null) {
                removeAbilityInvisibility(player);
            }
        }

        eligibleTicks.clear();
        abilityInvisibility.clear();
    }
}*/
