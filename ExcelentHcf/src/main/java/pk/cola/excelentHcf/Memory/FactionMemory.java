package pk.cola.excelentHcf.Memory;

import pk.cola.excelentHcf.Faction.F.Faction;

import java.util.*;

public class FactionMemory {
    private final Set<Faction> factionSet = new HashSet<>();
    private final HashMap<UUID, Faction> factionBy_UUID = new HashMap<>(); //Faction UUID
    private final HashMap<String, Faction> factionBy_Name = new HashMap<>(); //Faction Name


    private static final FactionMemory faction = new FactionMemory();

    public static FactionMemory getInstance(){
        return  faction;
    }

    public Optional<Faction> getFactionbyId(UUID uuid) {
        return Optional.ofNullable(factionBy_UUID.get(uuid));
    }


    public Optional<Faction> getFactionbyName(String name) {
        return Optional.ofNullable(factionBy_Name.get(name));
    }
    public Set<Faction> getFactionSet(){
        return Collections.unmodifiableSet(factionSet);
    }


    public void addFaction(Faction faction) {
        factionBy_UUID.put(faction.getId(),faction);
        factionBy_Name.put(faction.getNombreMemory(),faction);
        factionSet.add(faction);
    }


    public void removeFaction(Faction faction) {
        factionBy_UUID.remove(faction.getId());
        factionBy_Name.remove(faction.getNombreMemory());
        factionSet.remove(faction);

    }

    public boolean containFaction(Faction faction) {
        return factionSet.contains(faction);
    }

}
