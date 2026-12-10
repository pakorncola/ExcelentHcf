package pk.cola.excelentHcf.scheduler;

import pk.cola.excelentHcf.Faction.InvitationManager;

import java.time.Instant;

public final class InvitationExpirationScheduler implements Runnable {

    private final InvitationManager invitationManager;

    public InvitationExpirationScheduler(
            InvitationManager invitationManager
    ) {
        this.invitationManager = invitationManager;
    }

    @Override
    public void run() {
        invitationManager.removeExpired(
                Instant.now()
        );
    }

}
