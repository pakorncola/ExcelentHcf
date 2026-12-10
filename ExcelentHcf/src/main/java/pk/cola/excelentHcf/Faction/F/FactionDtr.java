package pk.cola.excelentHcf.Faction.F;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

public class FactionDtr {
    private final UUID factionDtrID;
    private final UUID factionID;
    private int dtr;
    private boolean isRegen;
    private boolean isRaid;

    public FactionDtr(UUID factionID) {
        this.factionID = factionID;
        this.factionDtrID = UUID.randomUUID();

    }
    @JsonCreator
    public FactionDtr(
            @JsonProperty("factionDtrID") UUID factionDtrID,
            @JsonProperty("factionID") UUID factionID,
            @JsonProperty("dtr") int dtr,
            @JsonProperty("regen") boolean regen,
            @JsonProperty("raid") boolean raid) {
        this.factionDtrID = factionDtrID;
        this.factionID = factionID;
        this.dtr = dtr;
        this.isRegen = regen;
        this.isRaid = raid;
    }

    public UUID getFactionID() {
        return factionID;
    }

    public boolean getRaid() {
        return isRaid;
    }

    public int getDtr() {
        return dtr;
    }

    public UUID getFactionDtrID() {
        return factionDtrID;
    }

    public boolean getRegen() {
        return isRegen;
    }

    public void setRegen(boolean bool){
        this.isRegen = bool;
    }
    public void setRaid(boolean bool) {this.isRaid = bool;}

    public void setDtr(int dtr) {
        this.dtr = dtr;
    }
}
