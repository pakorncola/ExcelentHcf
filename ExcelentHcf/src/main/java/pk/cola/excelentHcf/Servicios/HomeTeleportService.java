package pk.cola.excelentHcf.Servicios;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.PendingHomeTeleport;
import pk.cola.excelentHcf.scheduler.SchedulerManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class HomeTeleportService {
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();
    private static final long TELEPORT_DELAY_TICKS = config.getFaction().getTimeToTeleportHome().getSeconds() * 20;

    private final Plugin plugin;
    private final SchedulerManager schedulerManager;

    private final Map<UUID, PendingHomeTeleport> pendingTeleports =
            new HashMap<>();

    public HomeTeleportService(
            Plugin plugin,
            SchedulerManager schedulerManager
    ) {
        this.plugin = plugin;
        this.schedulerManager = schedulerManager;
    }

    public boolean start(Player player, Location destination) {
        if (destination == null || destination.getWorld() == null) {
            player.sendMessage("§cEl home de tu faction no es válido.");
            return false;
        }

        UUID playerId = player.getUniqueId();

        // Evitar múltiples teletransportes simultáneos.
        if (pendingTeleports.containsKey(playerId)) {
            player.sendMessage("§cYa tienes un teletransporte pendiente.");
            return false;
        }

        PendingHomeTeleport pending = new PendingHomeTeleport(
                playerId,
                player.getLocation(),
                destination
        );

        pendingTeleports.put(playerId, pending);

        player.sendMessage(
                "§aTeletransporte iniciado. No cambies de bloque ni recibas daño."
        );

        BukkitTask task = schedulerManager.register(
                new HomeTeleportTask(this, pending),
                1L,
                1L
        );

        pending.setTask(task);
        return true;
    }
    public double getTimeToTeleport(UUID playerId) {
        PendingHomeTeleport pending = pendingTeleports.get(playerId);

        if (pending == null) {
            return 0.00;
        }

        long totalMillis = config.getFaction().getTimeToTeleportHome().toMillis();


        long elapsedMillis = System.currentTimeMillis() - pending.getStartTimeMillis();


        long remainingMillis = Math.max(0, totalMillis - elapsedMillis);


        return (int) (remainingMillis / 1000);
    }

    public void cancel(UUID playerId, String reason) {
        PendingHomeTeleport pending = pendingTeleports.remove(playerId);

        if (pending == null) {
            return;
        }

        schedulerManager.cancel(pending.getTask());

        Player player = Bukkit.getPlayer(playerId);

        if (player != null && player.isOnline()) {
            player.sendMessage(reason);
        }
    }

    void tick(PendingHomeTeleport pending, long elapsedTicks) {
        UUID playerId = pending.getPlayerId();
        Player player = Bukkit.getPlayer(playerId);

        if (player == null || !player.isOnline()) {
            cancel(playerId, null);
            return;
        }

        if (!isSameBlock(
                player.getLocation(),
                pending.getStartLocation()
        )) {
            cancel(playerId, "§cTeletransporte cancelado: te moviste de bloque.");
            return;
        }

        if (elapsedTicks < TELEPORT_DELAY_TICKS) {
            return;
        }

        // Eliminar el estado antes de teletransportar.
        pendingTeleports.remove(playerId);
        schedulerManager.cancel(pending.getTask());

        boolean success = player.teleport(pending.getDestination());

        if (success) {
            player.sendMessage("§aHas sido teletransportado al home de tu faction.");
        } else {
            player.sendMessage("§cNo se pudo completar el teletransporte.");
        }
    }

    private boolean isSameBlock(Location current, Location start) {
        return current.getWorld() != null
                && start.getWorld() != null
                && current.getWorld().getUID().equals(start.getWorld().getUID())
                && current.getBlockX() == start.getBlockX()
                && current.getBlockY() == start.getBlockY()
                && current.getBlockZ() == start.getBlockZ();
    }

    public boolean isPending(UUID playerId) {
        return pendingTeleports.containsKey(playerId);
    }

    public void cancelAll() {
        for (UUID playerId :
                new ArrayList<>(pendingTeleports.keySet())) {
            cancel(playerId, null);
        }
    }
}