package pk.cola.excelentHcf.Aplicaciones;

import com.sk89q.worldguard.protection.managers.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Claims.ManagerRegion;
import pk.cola.excelentHcf.Comandos.Faction.FactionWhoData;
import pk.cola.excelentHcf.Economy.DepositAmount;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Faction.FactionInvitation;
import pk.cola.excelentHcf.Faction.InvitationManager;
import pk.cola.excelentHcf.Faction.ManagerFaction;
import pk.cola.excelentHcf.FactionEvents.FactionActionContext;
import pk.cola.excelentHcf.FactionEvents.FactionEvents;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.GUI.FactionWhoRenderer;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Servicios.FactionStorageService;
import pk.cola.excelentHcf.Servicios.FactionValidationService;
import pk.cola.excelentHcf.Servicios.HomeTeleportService;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class ApplicationFaction {
    private final FactionValidationService validationService = FactionValidationService.getInstance();
    private final ManagerFaction managerFaction = ManagerFaction.getInstance();
    private final FactionStorageService factionStorageService = FactionStorageService.getInstance();
    private final InvitationManager invitationManager = InvitationManager.getInstance();
    private final FactionWhoRenderer whoRenderer = FactionWhoRenderer.getInstance();
    private final ManagerRegion regionManager = ExcelentHcf.getManagerRegion();
    private final HomeTeleportService homeTeleportService;


    public ApplicationFaction(HomeTeleportService homeTeleportService){

        this.homeTeleportService = homeTeleportService;
    }
    public Faction factionCreate(OfflinePlayer owner, String factionName){
        UUID playerId = owner.getUniqueId();

        validationService.validateCreate(playerId, factionName);
        Faction faction = managerFaction.addFaction(playerId,factionName);
        factionStorageService.saveFaction(faction);

        return faction;

    }
    public void factionForceRemove(String name , Player p){
        validationService.validateRemove(name);
        Faction faction = factionStorageService.removeFaction(name);
        regionManager.removeRegion(faction);
        List<FactionMember> members = managerFaction.removeForceFaction(name, p);
        managerFaction.removePendings(members,homeTeleportService);

    }
    public void whoFaction(Player player, String factionName) {

        if (factionName != null) {
            String name = factionName.toLowerCase();

            validationService.validateWho(name);
            FactionWhoData data = managerFaction.getWhoFaction(name);
            whoRenderer.send(player, data);
        } else {
            validationService.validatePlayerInFaction(player.getUniqueId());
            FactionWhoData data = managerFaction.getWhoFaction(player);
            whoRenderer.send(player, data);

        }

    }
    public void factionInvite(Player inviter, Player target){

       Faction faction = validationService.validateInvite(inviter,target);
       Instant now = Instant.now();

       FactionInvitation invitation =
               new FactionInvitation(
                        faction.getId(),
                        inviter.getUniqueId(),
                        target.getUniqueId(),
                        now,
                        now.plusSeconds(60)
                );
       invitationManager.create(invitation);
       target.sendMessage("§aHas recibido una invitación de §e" + inviter.getName() + " §aa de lafaction §e" + faction.getNombreGUI() + "§a.");


    }
    public void factionAccept(Player target, String factionName){
        Faction faction = validationService.validateAccept(target,factionName.toLowerCase());
        FactionMember factionMember = managerFaction.addMember(target,faction);
        regionManager.addMember(faction,target.getUniqueId());
        factionStorageService.addMember(factionMember,faction);
        invitationManager.remove(target.getUniqueId(),faction.getId());

        target.sendMessage("§aTe has unido a la faction §e" + faction.getNombreGUI() + "§a.");

    }
    public void factionLeave(Player p){
        Faction faction = validationService.validateLeave(p);
        managerFaction.removeMember(p,faction);
        regionManager.removeMember(faction,p.getUniqueId());
        factionStorageService.removeMember(p,faction);
        homeTeleportService.cancel(p.getUniqueId(),"cancelando home, te saliste de la faction");

    }
    public void factionKick(Player kicker, OfflinePlayer kick){
        Faction faction = validationService.validateKick(kicker, kick);
        OfflinePlayer offlineKicker = Bukkit.getOfflinePlayer(kicker.getUniqueId());

        managerFaction.kickMember(kick,offlineKicker,faction);
        regionManager.removeMember(faction,kick.getUniqueId());
        factionStorageService.kickMember(kick,kicker,faction);

        if (kick.isOnline()){
            homeTeleportService.cancel(kick.getUniqueId(),"cancelando home, te votaron de la faction");
        }

    }
    public void factionDisband(Player player){
        Faction faction = validationService.validateDisband(player);
        regionManager.removeRegion(faction);
        factionStorageService.removeFaction(faction.getNombreMemory());
        List<FactionMember> members =  managerFaction.removeFaction(faction.getNombreMemory(),player);
        managerFaction.removePendings(members,homeTeleportService);




        player.sendMessage("Has disuelto tu Faction");

    }
    public void factionDeposit(Player player, DepositAmount depositAmount){
        Faction faction = validationService.validateDeposit(player, depositAmount);
        managerFaction.depositFaction(player,depositAmount,faction);
        factionStorageService.depositFaction(faction);

    }
    public void factionWithDraw(Player player, DepositAmount depositAmount){
        Faction faction = validationService.validateWithDrawFaction(player, depositAmount);
        managerFaction.withDrawFaction(player,depositAmount,faction);
        factionStorageService.withDrawFaction(faction);

    }
    public void factionPromote(Player promoter, OfflinePlayer target){
        Faction faction = validationService.validatePromote(promoter,target);
        FactionMember factionMember = managerFaction.promoteFaction(promoter,target,faction);
        factionStorageService.promoteFaction(factionMember);
    }
    public void factionDemote(Player demoter, OfflinePlayer target){
        Faction faction = validationService.validateDemote(demoter,target);
        FactionMember factionMember = managerFaction.demoteFaction(demoter,target,faction);
        factionStorageService.demoteFaction(factionMember);

    }
    public void factionSetLeader(Player leader, OfflinePlayer newLeader){
        Faction faction = validationService.validateSetLeader(leader,newLeader);
        FactionMember factionMember = managerFaction.setLeader(leader,newLeader,faction);
        factionStorageService.setLeader(factionMember,leader);
    }
    public void factionSetHome(Player player){
        Faction faction = validationService.validateSetHome(player, homeTeleportService);
        regionManager.setRegionHome(faction,player.getLocation(), player);

        player.sendMessage("Has Colocado el Home en tu Posicion exitosamente");
    }
    public void factionHome(Player player){
        Faction faction = validationService.validateHome(player);
        Location home = regionManager.getRegionHome(
                faction
        );
        if (!homeTeleportService.isPending(player.getUniqueId())){
            FactionEvents.action(
                    new FactionActionContext(

                            FactionActionType.HOME,

                            FactionActorType.PLAYER,

                            player.getUniqueId(),
                            player.getName(),

                            faction.getId(),
                            faction.getNombreMemory(),

                            null,
                            null,

                            regionManager.serializeLocation(player.getLocation()) + "/" + regionManager.serializeLocation(home),

                            Map.of()
                    )
            );
        };

        if (home == null) {
            player.sendMessage("§cTu faction todavía no tiene un home configurado.");
            return;
        }

        homeTeleportService.start(player, home);
    }

    public void claimWand(Player p){
        Faction faction = validationService.validateWand(p);
    }


    public void loadFactions(){
        factionStorageService.loadFactions();

    }

}
