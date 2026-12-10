package pk.cola.excelentHcf.Repositorios;

import org.bukkit.OfflinePlayer;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

public class FactionRepository {
    private static final FactionRepository instance = new FactionRepository();
    private final FactionMemory factionMemory = FactionMemory.getInstance();
    private final FactionMemberMemory factionMemberMemory = FactionMemberMemory.getInstance();
    private final FactionDtrMemory factionDtrMemory = FactionDtrMemory.getInstance();
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();

    private FactionRepository(){}
    public static FactionRepository getInstance(){
        return instance;
    }

    public boolean isNameExist(String name){
        if (name == null) {
            return false;
        }

        Optional<Faction> faction = factionMemory.getFactionbyName(name.toLowerCase());
        return faction.isPresent();
    }
    public boolean isMemberInFaction(OfflinePlayer Offlineplayer){
        if (Offlineplayer == null) {
            return false;
        }

        Optional<FactionMember> faction = factionMemberMemory.getMemberPlayer(Offlineplayer);
        return faction.isPresent();
    }
    public boolean isFullMembers(OfflinePlayer offlinePlayer){
        if (offlinePlayer == null) {
            return false;
        }
        Optional<FactionMember> factionMember = factionMemberMemory.getMemberPlayer(offlinePlayer);

        if (factionMember.isPresent()){
            ArrayList<FactionMember> factionMembers = factionMemberMemory.getMembersByFactionId(factionMember.get().getFactionID());
            return config.getFaction().getSize() == factionMembers.size();
        }

        return false;


    }
    public boolean isDtrMax(Faction faction){
        FactionDtr factionDtr = factionDtrMemory.getFactionDtrByIDFaction(faction.getId()).get();
        ArrayList<FactionMember> factionMembers = factionMemberMemory.getMembersByFactionId(faction.getId());
        return factionDtr.getDtr() == (config.getFaction().getDtr().getPorMiembro() * factionMembers.size() + config.getFaction().getDtr().getInicial());
    }
    public boolean isMemberRol(OfflinePlayer offlinePlayer, RolesFaction rol){
        if (offlinePlayer == null) {
            return false;
        }
        Optional<FactionMember> factionMember = factionMemberMemory.getMemberPlayer(offlinePlayer);
        return factionMember.map(member -> member.getRol().equals(rol)).orElse(false);
    }
    public RolesFaction getRolByPlayerOffline(OfflinePlayer player){
        return FactionMemberMemory.getInstance().getMemberPlayer(player).get().getRol();
    }
    public boolean isMembersEqualsFaction(OfflinePlayer member1, OfflinePlayer member2) {
        FactionMemberMemory factionMemberMemory = FactionMemberMemory.getInstance();

        FactionMember factionMember1 = factionMemberMemory
                .getMemberPlayer(member1)
                .orElse(null);

        FactionMember factionMember2 = factionMemberMemory
                .getMemberPlayer(member2)
                .orElse(null);

        if (factionMember1 == null || factionMember2 == null) {
            return false;
        }

        UUID factionId1 = factionMember1.getFactionID();
        UUID factionId2 = factionMember2.getFactionID();

        if (factionId1 == null || factionId2 == null) {
            return false;
        }

        return factionId1.equals(factionId2);
    }
    public boolean isMemberRolHighThathOtherMember(OfflinePlayer member1,OfflinePlayer member2){
        FactionMemberMemory factionMemberMemory = FactionMemberMemory.getInstance();

        FactionMember factionMember1 = factionMemberMemory.getMemberPlayer(member1).get();
        FactionMember factionMember2 = factionMemberMemory.getMemberPlayer(member2).get();

        return factionMember1.getRol().peso > factionMember2.getRol().peso;


    }






}
