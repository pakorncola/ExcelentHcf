package pk.cola.excelentHcf.scheduler;

import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public final class SchedulerManager {

    private final Plugin plugin;
    private final List<BukkitTask> tasks = new ArrayList<>();

    public SchedulerManager(Plugin plugin) {
        this.plugin = plugin;
    }

    public BukkitTask register(
            Runnable runnable,
            long delay,
            long period
    ) {

        BukkitTask task =
                plugin.getServer()
                        .getScheduler()
                        .runTaskTimer(
                                plugin,
                                runnable,
                                delay,
                                period
                        );

        tasks.add(task);
        return task;

    }
    public BukkitTask registerLater(
            Runnable runnable,
            long delay
    ) {
        BukkitTask task = plugin.getServer()
                .getScheduler()
                .runTaskLater(plugin, runnable, delay);

        tasks.add(task);
        return task;
    }
    public void cancel(BukkitTask task) {
        if (task == null) {
            return;
        }

        task.cancel();
        tasks.remove(task);
    }
    public void forget(BukkitTask task) {
        if (task != null) {
            tasks.remove(task);
        }
    }

    public void cancelAll() {

        for (BukkitTask task : tasks) {
            task.cancel();
        }

        tasks.clear();
    }
}
