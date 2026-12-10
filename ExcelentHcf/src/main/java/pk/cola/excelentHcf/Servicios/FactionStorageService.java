package pk.cola.excelentHcf.Servicios;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Claims.ManagerRegion;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Faction.ManagerFaction;
import pk.cola.excelentHcf.FactionEvents.FactionActionContext;
import pk.cola.excelentHcf.FactionEvents.FactionEvents;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Memory.PlayerClassMemory;
import pk.cola.excelentHcf.Player.PlayerClassData;
import pk.cola.excelentHcf.Storage.FactionStorage;

import java.io.IOException;
import java.util.*;

public class FactionStorageService {
    private static final FactionStorage factionStorage = ExcelentHcf.getFactionStorage();
    private static final FactionStorageService instance = new FactionStorageService();
    private final ManagerRegion regionManager = ExcelentHcf.getManagerRegion();
    private FactionStorageService(){

    }
    public static FactionStorageService getInstance(){
        return instance;
    }

    public void saveFaction(Faction faction){
       ArrayList <FactionMember> factionMembers = FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId());
       FactionDtr factionDtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId()).get();

       for (FactionMember factionMember: factionMembers){
           try {
               OfflinePlayer player = Bukkit.getOfflinePlayer(factionMember.getPlayerID());
               factionStorage.members().save(player.getName(),factionMember);
           } catch (Exception e) {
               throw new RuntimeException(e);

           }

       }
        try {
            factionStorage.factions().save(faction.getNombreMemory(),faction);
            factionStorage.dtrs().save(faction.getNombreMemory(),factionDtr);
        } catch (Exception e) {
            throw new RuntimeException(e);

        }



    }
    public Faction removeFaction(String factionName){
        FactionMemory factionMemory = FactionMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        Faction faction = factionMemory.getFactionbyName(factionName.toLowerCase()).orElseThrow();
        ArrayList<FactionMember> members = memberMemory.getMembersByFactionId(faction.getId());

        for (FactionMember member: members){
            try {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(member.getPlayerID());
                factionStorage.members().delete(offlinePlayer.getName());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        try {
            factionStorage.dtrs().delete(faction.getNombreMemory());
            factionStorage.factions().delete(faction.getNombreMemory());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return faction;



    }
    public void addMember(FactionMember member, Faction faction){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(member.getPlayerID());
        FactionDtr factionDtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId()).get();


        try {
            factionStorage.members().save(offlinePlayer.getName(),member);
            factionStorage.dtrs().save(faction.getNombreMemory(),factionDtr);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    public void removeMember(Player p, Faction faction){
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
        ArrayList<FactionMember> factionMembers = memberMemory.getMembersByFactionId(faction.getId());
        FactionDtr factionDtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId()).get();

        if (factionMembers.isEmpty()){
            ManagerFaction.getInstance().removeFaction(faction.getNombreGUI(), p);
            regionManager.removeRegion(faction);

            try {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
                factionStorage.dtrs().delete(faction.getNombreMemory());
                factionStorage.factions().delete(faction.getNombreMemory());
                factionStorage.members().delete(offlinePlayer.getName());

            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            p.sendMessage("La faction se elimino porque eras la unica persona");
            return;

        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
        regionManager.removeMember(faction,offlinePlayer.getUniqueId());
        try {

            factionStorage.members().delete(offlinePlayer.getName());
            for (FactionMember member: factionMembers){
                if (member.getRol().equals(RolesFaction.CAPTAIN)){
                    OfflinePlayer newCapitan = Bukkit.getOfflinePlayer(member.getPlayerID());
                    factionStorage.members().save(newCapitan.getName(),member);

                    if (newCapitan.isOnline()){
                        Player player = Bukkit.getPlayer(newCapitan.getUniqueId());
                        player.sendMessage("Te has vuelto el Lider!");
                    }
                    break;
                }
            }
            factionStorage.dtrs().save(faction.getNombreMemory(),factionDtr);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        p.sendMessage("Te has salido de la faction");

    }
    public void kickMember(OfflinePlayer kick, Player kicker, Faction faction){
        //ta bien?
        FactionDtr factionDtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId()).get();

        try {
            factionStorage.members().delete(kick.getName());
            factionStorage.dtrs().save(faction.getNombreMemory(),factionDtr);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (kick.isOnline()){
            Player online = kick.getPlayer();
            online.sendMessage("Te han expulsado de la Faction");
        }

        kicker.sendMessage("Has expulsado de la faction a " + kick.getName());

    }
    public void depositFaction(Faction faction){
        try {
            factionStorage.factions().save(faction.getNombreMemory(),faction);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void withDrawFaction(Faction faction){
        try {
            factionStorage.factions().save(faction.getNombreMemory(),faction);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void promoteFaction(FactionMember target){
        try {
            OfflinePlayer offTarget = Bukkit.getOfflinePlayer(target.getPlayerID());
            factionStorage.members().save(offTarget.getName(), target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void demoteFaction(FactionMember target){
        try {
            OfflinePlayer offTarget = Bukkit.getOfflinePlayer(target.getPlayerID());
            factionStorage.members().save(offTarget.getName(), target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void setLeader(FactionMember newLeader, Player oldLeader){
        try {
            OfflinePlayer offNewLeader = Bukkit.getOfflinePlayer(newLeader.getPlayerID());
            OfflinePlayer offOldLeader = Bukkit.getOfflinePlayer(oldLeader.getUniqueId());
            FactionMember memberOldLeader = FactionMemberMemory.getInstance().getMemberPlayer(offOldLeader).get();

            factionStorage.members().save(offNewLeader.getName(),newLeader);
            factionStorage.members().save(offOldLeader.getName(),memberOldLeader);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public void modifyDtrFaction(Faction faction, FactionDtr factionDtr, Player player){
        try {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());
            factionStorage.dtrs().save(faction.getNombreMemory(),factionDtr);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void loadFactions() {

        try {

            List<Faction> factions = factionStorage.factions().loadAll();

            List<FactionMember> members = factionStorage.members().loadAll();

            List<FactionDtr> dtrs = factionStorage.dtrs().loadAll();
            List<PlayerClassData> classPlayer = factionStorage.playerClasses().loadAll();

            for (Faction faction : factions) {
                FactionMemory.getInstance().addFaction(faction);
            }

            for (FactionMember member : members) {
                FactionMemberMemory.getInstance().addMember(member);
            }

            for (FactionDtr dtr : dtrs) {
                FactionDtrMemory.getInstance().addFactionDtr(dtr);
            }
            for (PlayerClassData classData: classPlayer){
                PlayerClassMemory.instance().addMemberClass(classData);
            }

        } catch (Exception e) {
            throw new RuntimeException("Could not load factions", e);
        }
    }


}
