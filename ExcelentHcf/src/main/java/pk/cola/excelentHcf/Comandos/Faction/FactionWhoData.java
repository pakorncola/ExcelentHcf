package pk.cola.excelentHcf.Comandos.Faction;

import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;

import java.util.ArrayList;

public final class FactionWhoData {

    private final Faction faction;
    private final ArrayList<FactionMember> members;
    private final FactionDtr dtr;

    public FactionWhoData(
            Faction faction,
            ArrayList<FactionMember> members,
            FactionDtr dtr
    ) {
        this.faction = faction;
        this.members = members;
        this.dtr = dtr;
    }

    public Faction getFaction() {
        return faction;
    }

    public ArrayList<FactionMember> getMembers() {
        return members;
    }

    public FactionDtr getDtr() {
        return dtr;
    }
}
