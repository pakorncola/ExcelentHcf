package pk.cola.excelentHcf.Faction;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionWhoData;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.Economy.DepositAmount;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Faction.Team.FactionTeam;
import pk.cola.excelentHcf.FactionEvents.FactionActionContext;
import pk.cola.excelentHcf.FactionEvents.FactionEvents;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.Hooks.VaultHook;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Servicios.HomeTeleportService;

import java.util.*;

public class ManagerFaction {
    private static final ManagerFaction instance = new ManagerFaction();
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();
    //la DataBase


    private ManagerFaction(){}
    public static ManagerFaction getInstance(){
        return instance;
    }

    public Faction addFaction(UUID offLinePlayerUUID, String nameFaction){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(offLinePlayerUUID);

        Faction faction = new Faction(nameFaction,offlinePlayer);
        FactionMember factionMember = new FactionMember(offlinePlayer.getUniqueId(),faction.getId(), RolesFaction.LEADER);
        FactionDtr factionDtr = new FactionDtr(faction.getId());

        factionDtr.setDtr(config.getFaction().getDtr().getInicial() + config.getFaction().getDtr().getPorMiembro());


        //añadir en DB
        FactionMemory.getInstance().addFaction(faction);
        FactionMemberMemory.getInstance().addMember(factionMember);
        FactionDtrMemory.getInstance().addFactionDtr(factionDtr);


        FactionTeam.createTeam(nameFaction);
        FactionTeam.addMember(nameFaction,offlinePlayer.getName());

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.CREATE_FACTION,

                        FactionActorType.PLAYER,

                        offlinePlayer.getUniqueId(),
                        offlinePlayer.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        null,

                        Map.of()
                )
        );



        return faction;
    }
    public List<FactionMember>  removeFaction(String name, Player p) {

        FactionMemory factionMemory = FactionMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();

        Faction faction = factionMemory.getFactionbyName(name.toLowerCase()).orElseThrow();
        List<FactionMember> factionMembers = memberMemory.getMembersByFactionId(faction.getId());
        UUID factionId = faction.getId();
        VaultHook.removeBank(name);
        FactionTeam.deleteFaction(faction);

        memberMemory.removeMembersByFactionId(factionId);
        dtrMemory.removeFactionDtr(factionId);
        factionMemory.removeFaction(faction);

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.DISBAND_FACTION,

                        FactionActorType.PLAYER,

                        p.getUniqueId(),
                        p.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        null,

                        Map.of()
                )
        );
        return factionMembers;
    }
    public void removePendings(List<FactionMember>  members, HomeTeleportService homeTeleportService){
        for (FactionMember factionMember: members){
            homeTeleportService.cancel(factionMember.getPlayerID(),"Te han eliminado la faction!");
        }
    }
    public List<FactionMember> removeForceFaction(String name, Player p) {

        FactionMemory factionMemory = FactionMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();

        Faction faction = factionMemory.getFactionbyName(name.toLowerCase()).orElseThrow();
        List<FactionMember> factionMembers = memberMemory.getMembersByFactionId(faction.getId());

        UUID factionId = faction.getId();
        VaultHook.removeBank(name);
        FactionTeam.deleteFaction(faction);

        memberMemory.removeMembersByFactionId(factionId);
        dtrMemory.removeFactionDtr(factionId);
        factionMemory.removeFaction(faction);



        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.FORCE_DISBAND,

                        FactionActorType.PLAYER,

                        p.getUniqueId(),
                        p.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        null,

                        Map.of()
                )
        );

        return factionMembers;
    }

    public FactionWhoData getWhoFaction(String name) {
        FactionMemory factionMemory = FactionMemory.getInstance();
        Faction faction = factionMemory.getFactionbyName(name).get();

        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();

        ArrayList<FactionMember> members = memberMemory.getMembersByFactionId(faction.getId());

        FactionDtr dtr = dtrMemory.getFactionDtrByIDFaction(faction.getId()).get();


        return new FactionWhoData(
                faction,
                members,
                dtr
        );
    }
    public FactionMember addMember(Player player, Faction faction){
        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        FactionDtr dtr = dtrMemory.getFactionDtrByIDFaction(faction.getId()).get();
        FactionMember factionMember = new FactionMember(player.getUniqueId(),faction.getId(),RolesFaction.MEMBER);

        memberMemory.addMember(factionMember);
        dtrMemory.getFactionDtrByIDFaction(faction.getId()).get().setDtr(dtr.getDtr() + config.getFaction().getDtr().getPorMiembro());

        FactionTeam.addMember(faction.getNombreGUI(),player.getName());

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.JOIN_MEMBER,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        null,

                        Map.of()
                )
        );

        return factionMember;


    };
    public FactionMember removeMember(Player player, Faction faction){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());

        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        FactionMember factionMember = memberMemory.getMemberPlayer(offlinePlayer).get();
        RolesFaction memberROl = factionMember.getRol();

        dtrMemory.getFactionDtrByIDFaction(faction.getId()).get()
                .setDtr(dtrMemory.getFactionDtrByIDFaction(faction.getId()).get().getDtr() - config.getFaction().getDtr().getPorMiembro());

        memberMemory.removeMember(factionMember);
        ArrayList<FactionMember> factionMembers = memberMemory.getMembersByFactionId(faction.getId());
        if (!factionMembers.isEmpty() && memberROl.equals(RolesFaction.CAPTAIN)){
            FactionTeam.removeMember(faction.getNombreGUI(),player.getName());
            memberMemory.getMembersByFactionId(faction.getId()).getFirst().setRol(RolesFaction.CAPTAIN);

        }
        FactionTeam.removeMember(faction.getNombreGUI(),player.getName());

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.LEAVE_MEMBER,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        null,

                        Map.of()
                )
        );

        return factionMember;

    }
    public FactionMember kickMember(OfflinePlayer playerKick, OfflinePlayer playerKicker, Faction faction){

        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        FactionMember factionMember = memberMemory.getMemberPlayer(playerKick).get();

        dtrMemory.getFactionDtrByIDFaction(faction.getId()).get()
                .setDtr(dtrMemory.getFactionDtrByIDFaction(faction.getId()).get().getDtr() - config.getFaction().getDtr().getPorMiembro());

        FactionTeam.removeMember(faction.getNombreGUI(),playerKick.getName());
        memberMemory.removeMember(factionMember);


        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.KICK_MEMBER,

                        FactionActorType.PLAYER,

                        playerKicker.getUniqueId(),
                        playerKicker.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        playerKick.getUniqueId(),
                        playerKick.getName(),

                        null,

                        Map.of()
                )
        );

        return factionMember;

    }

    public void depositFaction(Player player, DepositAmount depositAmount, Faction faction){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());

        double playerMoney = VaultHook.getBalanced(offlinePlayer);


        if (depositAmount.isPercentage()){
            int moneyInt =  (int) Math.round(depositAmount.amount() * playerMoney * 0.01);
            VaultHook.withDrawPlayer(offlinePlayer,moneyInt);
            FactionMemory.getInstance().getFactionbyId(faction.getId()).get().addMoneyFaction(moneyInt);
            player.sendMessage("Has depositado " + moneyInt + "("+ depositAmount.amount() + "%)");
            FactionEvents.action(
                    new FactionActionContext(

                            FactionActionType.DEPOSIT_FACTION,

                            FactionActorType.PLAYER,

                            player.getUniqueId(),
                            player.getName(),

                            faction.getId(),
                            faction.getNombreMemory(),

                            null,
                            String.valueOf(moneyInt),

                            null,

                            Map.of()
                    )
            );

            return;
        }
        if (depositAmount.isAll()){
            VaultHook.withDrawPlayer(offlinePlayer,playerMoney);
            FactionMemory.getInstance().getFactionbyId(faction.getId()).get().addMoneyFaction( (int)playerMoney);
            player.sendMessage("Has depositado todo tu dinero (" + playerMoney + ")" );
            FactionEvents.action(
                    new FactionActionContext(

                            FactionActionType.DEPOSIT_FACTION,

                            FactionActorType.PLAYER,

                            player.getUniqueId(),
                            player.getName(),

                            faction.getId(),
                            faction.getNombreMemory(),

                            null,
                            String.valueOf(playerMoney),

                            null,

                            Map.of()
                    )
            );
            return;
        }
        VaultHook.withDrawPlayer(offlinePlayer, (int) depositAmount.amount());
        FactionMemory.getInstance().getFactionbyId(faction.getId()).get().addMoneyFaction( (int) depositAmount.amount());

        player.sendMessage("Has depositado " + depositAmount.amount());

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.DEPOSIT_FACTION,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        String.valueOf(depositAmount.amount()),

                        null,

                        Map.of()
                )
        );


    }
    public void withDrawFaction(Player player, DepositAmount depositAmount, Faction faction){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());
        int moneyFaction = faction.getMoneyFaction();

        if (depositAmount.isPercentage()){
            int moneyInt =  (int) Math.round(depositAmount.amount() * moneyFaction * 0.01);
            VaultHook.depositPlayer(offlinePlayer,moneyInt);
            FactionMemory.getInstance().getFactionbyId(faction.getId()).get().removeMoneyFaction(moneyInt);

            player.sendMessage("Has retirado " + moneyInt + "("+ depositAmount.amount() + "%)");
            FactionEvents.action(
                    new FactionActionContext(

                            FactionActionType.WITHDRAW_FACTION,

                            FactionActorType.PLAYER,

                            player.getUniqueId(),
                            player.getName(),

                            faction.getId(),
                            faction.getNombreMemory(),

                            null,
                            String.valueOf(moneyInt),

                            null,

                            Map.of()
                    )
            );
            return;
        }
        if (depositAmount.isAll()){
            VaultHook.depositPlayer(offlinePlayer,moneyFaction);
            FactionMemory.getInstance().getFactionbyId(faction.getId()).get().removeMoneyFaction(moneyFaction);
            player.sendMessage("Has retirado todo el dinero de la Faction (" + moneyFaction + ")" );
            FactionEvents.action(
                    new FactionActionContext(

                            FactionActionType.WITHDRAW_FACTION,

                            FactionActorType.PLAYER,

                            player.getUniqueId(),
                            player.getName(),

                            faction.getId(),
                            faction.getNombreMemory(),

                            null,
                            String.valueOf(moneyFaction),

                            null,

                            Map.of()
                    )
            );
            return;
        }

        VaultHook.depositPlayer(offlinePlayer, (int) depositAmount.amount());
        FactionMemory.getInstance().getFactionbyId(faction.getId()).get().removeMoneyFaction((int)depositAmount.amount());

        player.sendMessage("Has retirado" + depositAmount.amount());

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.WITHDRAW_FACTION,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        String.valueOf(depositAmount.amount()),

                        null,

                        Map.of()
                )
        );
    }
    public FactionMember promoteFaction(Player promoter,OfflinePlayer target, Faction faction ){
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        RolesFaction rolTargetBefore = memberMemory.getMemberPlayer(target).get().getRol();
        RolesFaction rolTargetAfter = rolTargetBefore.promote();
        memberMemory.getMemberPlayer(target).get().setRol(rolTargetAfter);

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.PROMOTE_MEMBER,

                        FactionActorType.PLAYER,

                        promoter.getUniqueId(),
                        promoter.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        target.getUniqueId(),
                        target.getName(),

                        rolTargetAfter.toString().concat("/"+rolTargetBefore),

                        Map.of()
                )
        );

        promoter.sendMessage("Has promovido a " + target.getName() + " al Rol " + rolTargetAfter.toString());

        return memberMemory.getMemberPlayer(target).get();

    }
    public FactionMember demoteFaction(Player demoter,OfflinePlayer target, Faction faction ){
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();

        RolesFaction rolTargetBefore = memberMemory.getMemberPlayer(target).get().getRol();
        RolesFaction rolTargetAfter = rolTargetBefore.demote();
        memberMemory.getMemberPlayer(target).get().setRol(rolTargetAfter);

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.DEMOTE_MEMBER,

                        FactionActorType.PLAYER,

                        demoter.getUniqueId(),
                        demoter.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        target.getUniqueId(),
                        target.getName(),

                        rolTargetAfter.toString().concat("/"+rolTargetBefore),

                        Map.of()
                )
        );

        demoter.sendMessage("Has demoteado a " + target.getName() + " al Rol " + rolTargetAfter.toString());

        return memberMemory.getMemberPlayer(target).get();

    }
    public FactionMember setLeader(Player leader, OfflinePlayer newLeader, Faction faction){
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
        OfflinePlayer offlineLeader = Bukkit.getOfflinePlayer(leader.getUniqueId());

        memberMemory.getMemberPlayer(newLeader).get().setRol(RolesFaction.LEADER);
        memberMemory.getMemberPlayer(offlineLeader).get().setRol(RolesFaction.CO_LEADER);

        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.SET_LEADER,

                        FactionActorType.PLAYER,

                        leader.getUniqueId(),
                        leader.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        newLeader.getUniqueId(),
                        newLeader.getName(),
                        null,
                        Map.of()
                )
        );
        leader.sendMessage("has Asignado a tu compañero como lider exitosamente");

        return  memberMemory.getMemberPlayer(newLeader).get();

    }


    public FactionWhoData getWhoFaction(Player player) {
        FactionMemory factionMemory = FactionMemory.getInstance();
        FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
        FactionDtrMemory dtrMemory = FactionDtrMemory.getInstance();

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());

        FactionMember factionMember = memberMemory.getMemberPlayer(offlinePlayer).get();
        Faction faction = factionMemory.getFactionbyId(factionMember.getFactionID()).get();
        FactionDtr dtr = dtrMemory.getFactionDtrByIDFaction(faction.getId()).get();

        ArrayList<FactionMember> members = memberMemory.getMembersByFactionId(faction.getId());


        return new FactionWhoData(
                faction,
                members,
                dtr
        );
    }


}
