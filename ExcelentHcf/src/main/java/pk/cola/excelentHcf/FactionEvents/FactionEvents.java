package pk.cola.excelentHcf.FactionEvents;

import org.bukkit.Bukkit;

public final class FactionEvents {
    private FactionEvents() {
    }

    public static void action(
            FactionActionContext context
    ) {

        Bukkit.getPluginManager().callEvent(
                new FactionActionEvent(context)
        );
    }

    public static void memoryChange(
            FactionMemoryChangeContext context
    ) {

        Bukkit.getPluginManager().callEvent(
                new FactionMemoryChangeEvent(context)
        );
    }
}
