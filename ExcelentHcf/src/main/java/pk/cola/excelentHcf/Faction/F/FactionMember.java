package pk.cola.excelentHcf.Faction.F;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class FactionMember {
    private final UUID factionMemberID;
    private final UUID playerID;
    private RolesFaction rol;
    private final UUID factionID;



    public FactionMember(UUID playerID, UUID factionID, RolesFaction rol) {
        this.playerID= playerID;
        this.factionID = factionID;
        this.rol = rol;

        factionMemberID = UUID.randomUUID();


    }
    @JsonCreator
    public FactionMember(
            @JsonProperty("factionMemberID") UUID factionMemberID,
            @JsonProperty("playerID") UUID playerID,
            @JsonProperty("factionID") UUID factionID,
            @JsonProperty("rol") RolesFaction rol

    ) {
        this.factionMemberID = factionMemberID;
        this.playerID = playerID;
        this.factionID = factionID;
        this.rol = rol;

    }

    public UUID getPlayerID() {
        return playerID;
    }
    public RolesFaction getRol() {
        return rol;
    }
    public UUID getFactionMemberID(){
        return factionMemberID;
    }
    public UUID getFactionID(){
        return factionID;
    }

    public void setRol(RolesFaction rol){
        this.rol = rol;
    }



    @Override
    public String toString() {
        return "FactionMember{" +
                "id=" + factionMemberID +
                ", playerID=" + playerID +
                ", faction=" + factionID +
                ", rol=" + rol +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        FactionMember miembro = (FactionMember) obj;
        return Objects.equals(factionMemberID, miembro.factionMemberID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(factionMemberID);
    }

}
