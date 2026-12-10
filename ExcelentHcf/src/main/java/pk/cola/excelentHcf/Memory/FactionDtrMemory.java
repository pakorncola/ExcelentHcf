package pk.cola.excelentHcf.Memory;

import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;

import java.util.*;

public class FactionDtrMemory {
    private final Set<FactionDtr> factionDtrSet = new HashSet<>();
    private final HashMap<UUID, FactionDtr> factionDtrBy_UUIDFaction = new HashMap<>();

    public static FactionDtrMemory instance = new FactionDtrMemory();
    private FactionDtrMemory(){

    }
    public static FactionDtrMemory getInstance(){
        return instance;
    }

    public void addFactionDtr(FactionDtr factionDtr){
        factionDtrSet.add(factionDtr);
        factionDtrBy_UUIDFaction.put(factionDtr.getFactionID(),factionDtr);
    }
    public void removeFactionDtr(FactionDtr factionDtr){
        factionDtrSet.remove(factionDtr);
        factionDtrBy_UUIDFaction.remove(factionDtr.getFactionID());
    }
    public Optional<FactionDtr> getFactionDtrByIDFaction(UUID id){
        return Optional.ofNullable(factionDtrBy_UUIDFaction.get(id));
    }
    public void removeFactionDtr(UUID factionId) {

        FactionDtr dtr =
                factionDtrBy_UUIDFaction.remove(factionId);

        if (dtr == null) {
            return;
        }

        factionDtrSet.removeIf(existing ->
                existing.getFactionDtrID()
                        .equals(dtr.getFactionDtrID())
        );
    }

}
