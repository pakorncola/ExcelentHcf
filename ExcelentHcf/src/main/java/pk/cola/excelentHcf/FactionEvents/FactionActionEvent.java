package pk.cola.excelentHcf.FactionEvents;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class FactionActionEvent extends Event {

    private static final HandlerList HANDLERS =
            new HandlerList();

    private final FactionActionContext context;

    public FactionActionEvent(
            FactionActionContext context
    ) {
        this.context = context;
    }

    public FactionActionContext getContext() {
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