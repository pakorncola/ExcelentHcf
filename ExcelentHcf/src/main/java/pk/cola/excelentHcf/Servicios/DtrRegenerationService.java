package pk.cola.excelentHcf.Servicios;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.scheduler.SchedulerManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class DtrRegenerationService {

    private final Plugin plugin;
    private final SchedulerManager schedulerManager;
    private final PluginConfig pluginConfig;

    private final Map<UUID, BukkitTask> waitingTasks = new HashMap<>();
    private final Map<UUID, BukkitTask> regenerationTasks = new HashMap<>();
    private final Map<UUID, Long> waitingStartTimes = new HashMap<>();
    private final Map<UUID, Long> regenerationStartTimes = new HashMap<>();

    public DtrRegenerationService(
            Plugin plugin,
            SchedulerManager schedulerManager, PluginConfig pluginConfig
    ) {
        this.plugin = plugin;
        this.schedulerManager = schedulerManager;
        this.pluginConfig = pluginConfig;
    }

    /**
     * Se llama cuando un miembro muere.
     *
     * Cancela cualquier regeneración activa y reinicia
     * el tiempo inicial de espera.
     */
    public void onFactionDeath(Faction faction, FactionDtr dtr) {
        UUID factionId = faction.getId();

        cancelWaiting(factionId);
        cancelRegeneration(factionId);


        dtr.setRegen(false);
        try {
            ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        long delay = getInitialDelayTicks();

        BukkitTask task = schedulerManager.registerLater(
                () -> {
                    waitingTasks.remove(factionId);
                    startRegeneration(faction);
                },
                delay
        );

        waitingTasks.put(factionId, task);
        waitingStartTimes.put(faction.getId(), System.currentTimeMillis());
    }
    public void updateRaidState(Faction faction, FactionDtr dtr) {
        UUID factionId = faction.getId();

        boolean shouldBeRaid = dtr.getDtr() <= 0;
        boolean isRaid = dtr.getRaid();

        if (shouldBeRaid == isRaid) {
            return;
        }
        Bukkit.getConsoleSender().sendMessage(shouldBeRaid+ "//" + isRaid );

        boolean success;

        if (shouldBeRaid) {
            success = ExcelentHcf.getManagerRegion().enableRaid(faction);
        } else {
            success = ExcelentHcf.getManagerRegion().disableRaid(faction);
        }

        if (!success) {
            plugin.getLogger().warning(
                    "No se pudo cambiar el estado de Raid de "
                            + faction.getNombreMemory()
            );
            return;
        }

        dtr.setRaid(shouldBeRaid);

        try {
            ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(), dtr);
        } catch (Exception exception) {
            plugin.getLogger().severe(
                    "No se pudo guardar el estado de Raid de "
                            + faction.getNombreMemory()
                            + ": " + exception.getMessage()
            );
        }
    }

    /**
     * Inicia la regeneración sin tiempo inicial de espera.
     * Se utiliza al iniciar el plugin cuando una faction
     * tiene DTR inferior al máximo.
     */
    public void startRegeneration(Faction faction) {
        UUID factionId = faction.getId();

        cancelWaiting(factionId);
        cancelRegeneration(factionId);

        FactionDtr dtr = getFactionDtr(factionId);

        if (dtr == null) {
            return;
        }

        if (isDtrFull(faction)) {
            dtr.setRegen(false);
            try {
                ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }

        dtr.setRegen(true);
        try {
            ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        long interval = getRegenerationIntervalTicks();

        BukkitTask task = schedulerManager.register(
                () -> regenerateTick(faction),
                interval,
                interval
        );

        regenerationTasks.put(factionId, task);
        regenerationStartTimes.put(factionId, System.currentTimeMillis());
    }

    /**
     * Ejecuta un tick de regeneración.
     */
    private void regenerateTick(Faction faction) {
        UUID factionId = faction.getId();

        FactionDtr dtr = getFactionDtr(factionId);

        if (dtr == null) {
            cancelRegeneration(factionId);
            return;
        }

        double currentDtr = dtr.getDtr();
        double maxDtr = getMaxDtr(faction);

        if (currentDtr >= maxDtr) {
            dtr.setRegen(false);
            try {
                ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            cancelRegeneration(factionId);
            return;
        }

        double amount = getRegenerationAmount();

        // Evita superar el DTR máximo.
        double newDtr = Math.min(currentDtr + amount, maxDtr);

        dtr.setDtr((int) newDtr);

        updateRaidState(faction, dtr);

        if (dtr.getDtr() > 0){
            dtr.setRaid(false);
        }

        try {
            ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }



        // Si el DTR llegó al máximo, detener la regeneración.
        if (newDtr >= maxDtr) {
            dtr.setRegen(false);
            try {
                ExcelentHcf.getFactionStorage().dtrs().save(faction.getNombreMemory(),dtr);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            cancelRegeneration(factionId);
        }
    }

    public void cancelWaiting(UUID factionId) {
        BukkitTask task = waitingTasks.remove(factionId);
        waitingStartTimes.remove(factionId);


        if (task != null) {
            schedulerManager.cancel(task);
        }
    }

    public void cancelRegeneration(UUID factionId) {
        BukkitTask task = regenerationTasks.remove(factionId);

        regenerationStartTimes.remove(factionId);
        waitingStartTimes.remove(factionId);

        if (task != null && !task.isCancelled()) {
            schedulerManager.cancel(task);
        }
    }

    public void cancelAll() {
        for (BukkitTask task : waitingTasks.values()) {
            schedulerManager.cancel(task);
        }

        for (BukkitTask task : regenerationTasks.values()) {
            schedulerManager.cancel(task);
        }

        waitingTasks.clear();
        regenerationTasks.clear();
        waitingStartTimes.clear();
        regenerationStartTimes.clear();

    }

    private FactionDtr getFactionDtr(UUID factionId) {
        return FactionDtrMemory.getInstance()
                .getFactionDtrByIDFaction(factionId)
                .orElse(null);
    }

    private boolean isDtrFull(Faction faction) {
        FactionDtr dtr = getFactionDtr(faction.getId());

        return dtr == null || dtr.getDtr() >= getMaxDtr(faction);
    }

    private long getInitialDelayTicks() {
        return getInitialDelayMinutes() * 60L * 20L;
    }

    private long getRegenerationIntervalTicks() {
        return getRegenerationIntervalMinutes() * 60L * 20L;
    }
    public double getTimeUntilRegeneration(UUID factionId) {
        Long startTime = waitingStartTimes.get(factionId);

        if (startTime == null) {
            return 0.0;
        }

        long waitMillis = pluginConfig.getFaction()
                .getDtr()
                .getRegeneracion()
                .getTiempoInicial().toMillis();

        long elapsedMillis = System.currentTimeMillis() - startTime;
        long remainingMillis = Math.max(0L, waitMillis - elapsedMillis);

        return remainingMillis / 1000.0;
    }
    public double getTimeUntilNextRegen(UUID factionId) {
        Long startTime = regenerationStartTimes.get(factionId);

        if (startTime == null) {
            return 0.0;
        }

        long intervalMillis = pluginConfig.getFaction()
                .getDtr()
                .getRegeneracion()
                .getIntervalo().toMillis();

        long elapsedMillis = System.currentTimeMillis() - startTime;
        long elapsedInCurrentInterval = elapsedMillis % intervalMillis;

        long remainingMillis = intervalMillis - elapsedInCurrentInterval;

        return remainingMillis / 1000.0;
    }

    /*
     * Conecta estos métodos con tu configuración tipada.
     * No son valores hardcodeados: representan los getters
     * que debes utilizar de tu sistema de configuración.
     */

    private long getInitialDelayMinutes() {
        return pluginConfig.getFaction()
                .getDtr().getRegeneracion().getTiempoInicial().toMinutes();
    }

    private long getRegenerationIntervalMinutes() {
        return pluginConfig.getFaction()
                .getDtr()
                .getRegeneracion()
                .getIntervalo().toMinutes();
    }

    private int getRegenerationAmount() {
        return pluginConfig.getFaction()
                .getDtr()
                .getRegeneracion()
                .getCantidad();
    }

    private int getMaxDtr(Faction faction) {
        return pluginConfig.getFaction()
                .getDtr()
                .getInicial()
                + getMemberCount(faction) * pluginConfig.getFaction()
                .getDtr()
                .getPorMiembro();
    }

    private int getMemberCount(Faction faction) {
        return FactionMemberMemory.getInstance()
                .getMembersByFactionId(faction.getId())
                .size();
    }


}
