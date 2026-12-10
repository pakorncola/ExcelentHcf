package pk.cola.excelentHcf.Config.Faction;

import java.time.Duration;

public final class FactionConfig {

    private final int size;
    private final long timeToTeleportHome;

    private final String worldClaims;
    private final FactionClaimConfig claim;


    private final FactionDtrConfig dtr;

    public FactionConfig(
            int size, long timeToTeleportHome, String worldClaims, FactionClaimConfig claim,
            FactionDtrConfig dtr
    ) {
        this.size = size;
        this.timeToTeleportHome = timeToTeleportHome;
        this.worldClaims = worldClaims;
        this.claim = claim;
        this.dtr = dtr;
    }

    public int getSize() {
        return size;
    }

    public Duration getTimeToTeleportHome() {
        return Duration.ofSeconds(timeToTeleportHome);
    }

    public FactionDtrConfig getDtr() {
        return dtr;
    }
    public String getWorldClaims(){
        return worldClaims;
    }

    public FactionClaimConfig getClaim() {
        return claim;
    }
}
