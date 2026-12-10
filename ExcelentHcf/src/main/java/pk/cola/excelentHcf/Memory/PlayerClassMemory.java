package pk.cola.excelentHcf.Memory;


import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Faction.F.Faction;

import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Player.PlayerClassData;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerClassMemory {
    private static final PlayerClassMemory instance = new PlayerClassMemory();
    private final HashMap<UUID, PlayerClassData> classByPlayerUUID = new HashMap<>();



    private PlayerClassMemory(){}

    public static PlayerClassMemory instance(){
        return instance;
    }

    public Optional<PlayerClassData> getMemberId(UUID uuid) {
        return Optional.ofNullable(classByPlayerUUID.get(uuid));
    }

    public Optional<PlayerClassData> getMemberClassPlayer(OfflinePlayer player) {
        return Optional.ofNullable(classByPlayerUUID.get(player.getUniqueId()));
    }

    public Optional<PlayerClassData> getOnlineMember(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null && player.isOnline()) {
            return getMemberId(uuid);
        }
        return Optional.empty();
    }
    public Optional<PlayerClassData> getOfflineMember(UUID uuid) {
        OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
        if (!player.isOnline()) {
            return getMemberId(uuid);
        }
        return Optional.empty();
    }


    public void addMemberClass(PlayerClassData playerClassData){
        classByPlayerUUID.put(playerClassData.getUuid(),playerClassData);
    }




}
