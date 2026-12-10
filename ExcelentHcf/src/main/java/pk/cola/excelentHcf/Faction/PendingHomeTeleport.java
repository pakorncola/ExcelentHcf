package pk.cola.excelentHcf.Faction;

import org.bukkit.Location;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;

public final class PendingHomeTeleport {

    private final UUID playerId;
    private final Location startLocation;
    private final Location destination;
    private final long startTimeMillis = System.currentTimeMillis();

    public long getStartTimeMillis() {
        return startTimeMillis;
    }
    private BukkitTask task;

    public PendingHomeTeleport(
            UUID playerId,
            Location startLocation,
            Location destination
    ) {
        this.playerId = playerId;
        this.startLocation = startLocation.clone();
        this.destination = destination.clone();
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Location getStartLocation() {
        return startLocation;
    }

    public Location getDestination() {
        return destination;
    }

    public BukkitTask getTask() {
        return task;
    }

    public void setTask(BukkitTask task) {
        this.task = task;
    }
}
