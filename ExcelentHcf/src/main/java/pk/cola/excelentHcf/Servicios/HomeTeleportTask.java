package pk.cola.excelentHcf.Servicios;

import pk.cola.excelentHcf.Faction.PendingHomeTeleport;

public final class HomeTeleportTask implements Runnable {

    private final HomeTeleportService service;
    private final PendingHomeTeleport pending;

    private long elapsedTicks;

    public HomeTeleportTask(
            HomeTeleportService service,
            PendingHomeTeleport pending
    ) {
        this.service = service;
        this.pending = pending;
    }

    @Override
    public void run() {
        elapsedTicks++;
        service.tick(pending, elapsedTicks);
    }
}
