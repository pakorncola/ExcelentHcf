package pk.cola.excelentHcf.FactionEvents;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class FactionMemoryChangeEvent extends Event {

    private static final HandlerList HANDLERS =
            new HandlerList();

    private final FactionMemoryChangeContext context;

    public FactionMemoryChangeEvent(
            FactionMemoryChangeContext context
    ) {
        this.context = context;
    }

    public FactionMemoryChangeContext getContext() {
        return context;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
