package pk.cola.excelentHcf.Servicios;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Claims.ManagerRegion;
import pk.cola.excelentHcf.Claims.Wand;
import pk.cola.excelentHcf.Economy.DepositAmount;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Excepciones.Faction.ExceptionFaction;
import pk.cola.excelentHcf.Excepciones.Types.FactionBusinessError;
import pk.cola.excelentHcf.Excepciones.Types.FactionPermissionError;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Faction.FactionInvitation;
import pk.cola.excelentHcf.Faction.InvitationManager;
import pk.cola.excelentHcf.Hooks.VaultHook;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Repositorios.FactionRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class FactionValidationService {
    private final FactionRepository repository = FactionRepository.getInstance();
    private final InvitationManager invitationManager = InvitationManager.getInstance();
    private final ManagerRegion managerRegion = ExcelentHcf.getManagerRegion();
    private static final FactionValidationService instance = new FactionValidationService();

    public FactionValidationService() {}
    public static FactionValidationService getInstance(){
        return instance;
    }

    public void validateCreate(UUID offPlayerId, String name) {

        validateName(name);
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(offPlayerId);

        if (repository.isNameExist(name)) {
            throw new ExceptionFaction(
                    FactionBusinessError.NAME_ALREADY_EXISTS
            );
        }

        validatePlayerFaction(offlinePlayer);
    }
    public void validatePlayerInFaction(UUID offPlayerId){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(offPlayerId);
        if (!repository.isMemberInFaction(offlinePlayer)){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOT_IN_FACTION
            );

        }


    }

    public void validateRemove(String name){
        validateFaction(name);
    }
    public void validateWho(String name){
        validateFaction(name);
    }

    private void validatePlayerFaction(OfflinePlayer offlinePlayer){
        if (repository.isMemberInFaction(offlinePlayer)) {
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_ALREADY_IN_FACTION
            );
        }
    }

    private void validateFaction(String name){
        validateName(name);
        if (!repository.isNameExist(name)) {
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NOT_FOUND
            );
        }
    }
    public Faction validateInvite(Player inviter , Player target){
        OfflinePlayer offlineInviter= Bukkit.getOfflinePlayer(inviter.getUniqueId());
        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayer(target.getUniqueId());

        validatePlayerInFaction(offlineInviter.getUniqueId());
        if (target == null){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_EXITS
            );
        }
        if (inviter.getUniqueId().equals(offlineTarget.getUniqueId())){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_EQUALS_INVITER
            );
        }
        if (repository.isFullMembers(offlineInviter)){
            throw new ExceptionFaction(
                    FactionBusinessError.MAX_MEMBER_FACTION
            );
        }
        if (!(repository.isMemberRol(offlineInviter, RolesFaction.LEADER) || repository.isMemberRol(offlineInviter, RolesFaction.CO_LEADER))){
            throw new ExceptionFaction(
                    FactionPermissionError.INSUFFICIENT_RANK
            );
        }


        Faction faction =
                FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlineInviter).get().getFactionID()).get();
        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }
        if (invitationManager.exists(offlineTarget.getUniqueId(), faction.getId())){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_ALREADY_INVITE
            );
        }
        validatePlayerFaction(offlineTarget);

        return faction;


    }
    public Faction validateAccept(Player target, String factionName){
        if (!repository.isNameExist(factionName)) {
            throw new ExceptionFaction(
                    FactionBusinessError.INVALID_NAME
            );
        }
        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayer(target.getUniqueId());
        validatePlayerFaction(offlineTarget);

        if (repository.isFullMembers(offlineTarget)){
            throw new ExceptionFaction(
                    FactionBusinessError.MAX_MEMBER_FACTION
            );
        }
        Faction faction = FactionMemory.getInstance().getFactionbyName(factionName).get();
        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }
        FactionInvitation invitation =
                invitationManager
                        .get(target.getUniqueId(), faction.getId())
                        .orElseThrow(() ->
                                new ExceptionFaction(
                                        FactionBusinessError.PLAYER_NO_INVITATION
                                )
                        );
        if (invitation.isExpired(Instant.now())) {

            invitationManager.remove(
                    target.getUniqueId(),
                    faction.getId()
            );

            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_EXPIRED_INVITATION
            );
        }
        return faction;

    }
    public Faction validateLeave(Player player){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());
        validatePlayerInFaction(offlinePlayer.getUniqueId());
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();

        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }

        return faction;

    }
    public Faction validateKick(Player kicker, OfflinePlayer kick){
        OfflinePlayer offlineKicker = Bukkit.getOfflinePlayer(kicker.getUniqueId());
        if (kick == null){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_EXITS
            );
        }

        validatePlayerInFaction(offlineKicker.getUniqueId());
        validatePlayerInFaction(kick.getUniqueId());

        if (kicker.getUniqueId().equals(kick.getUniqueId())){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_AUTOKICK
            );
        }
        if (!(repository.isMembersEqualsFaction(offlineKicker,kick))){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_INEQUALSFACTION
            );
        }
        //posible existencia del jugador, pero podria estar desconectado evaluar eso entodos los comandos

        if (!(repository.isMemberRol(offlineKicker, RolesFaction.LEADER) || repository.isMemberRol(offlineKicker, RolesFaction.CO_LEADER))){
            throw new ExceptionFaction(
                    FactionPermissionError.INSUFFICIENT_RANK
            );
        }
        if (!repository.isMemberRolHighThathOtherMember(offlineKicker,kick)){
            throw new ExceptionFaction(
                    FactionPermissionError.LOWER_RANK
            );
        }


        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(kicker).get().getFactionID()).get();
        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }

        return  faction;

    }
    public Faction validateDisband(Player p){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
        validatePlayerInFaction(offlinePlayer.getUniqueId());
        if (!(repository.isMemberRol(offlinePlayer, RolesFaction.LEADER))){
            throw new ExceptionFaction(
                    FactionPermissionError.INSUFFICIENT_RANK
            );
        }

        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();
        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }
        return faction;

    }
    public Faction validateDeposit(Player player, DepositAmount depositAmount){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());

        validatePlayerInFaction(offlinePlayer.getUniqueId());
        double playerMoney = VaultHook.getBalanced(offlinePlayer);
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();

        if (playerMoney <= 0){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_ENOUGH_MONEY
            );
        }
        if (depositAmount.isAll()){

            return faction;
        }

        if (depositAmount.isPercentage()){
            int moneyInt =  (int) Math.round(depositAmount.amount() * playerMoney * 0.01);

            if (moneyInt <= 0){
                throw new ExceptionFaction(
                        FactionBusinessError.PLAYER_NO_ENOUGH_MONEY
                );
            }

        }


        if (playerMoney < depositAmount.amount()){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_ENOUGH_MONEY
            );
        }
        return faction;


    }
    public Faction validateWithDrawFaction(Player player, DepositAmount depositAmount){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(player.getUniqueId());

        validatePlayerInFaction(offlinePlayer.getUniqueId());

        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();
        int moneyFaction =  faction.getMoneyFaction();
        if (moneyFaction <= 0){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MONEY
            );
        }
        if (depositAmount.isAll()){

            return faction;
        }

        if (depositAmount.isPercentage()){
            int moneyInt =  (int) Math.round(depositAmount.amount() * moneyFaction * 0.01);

            if (moneyInt <= 0){
                throw new ExceptionFaction(
                        FactionBusinessError.FACTION_NO_MONEY
                );
            }

        }

        if (moneyFaction < depositAmount.amount()){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MONEY
            );
        }
        return faction;
    }
    public Faction validatePromote(Player promoter, OfflinePlayer target){
        OfflinePlayer offlinePromoter = Bukkit.getOfflinePlayer(promoter.getUniqueId());
        if (target == null){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_EXITS
            );
        }

        validatePlayerInFaction(offlinePromoter.getUniqueId());
        validatePlayerInFaction(target.getUniqueId());

        if (offlinePromoter.getUniqueId().equals(target.getUniqueId())){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_AUTOPROMOTE
            );
        }
        //posible existencia del jugador, pero podria estar desconectado evaluar eso entodos los comandos
        if (!(repository.isMembersEqualsFaction(offlinePromoter,target))){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_INEQUALSFACTION
            );
        }

        if (!(repository.isMemberRol(offlinePromoter, RolesFaction.LEADER) || repository.isMemberRol(offlinePromoter, RolesFaction.CO_LEADER))){
            throw new ExceptionFaction(
                    FactionPermissionError.INSUFFICIENT_RANK
            );
        }


        RolesFaction promoterRole = repository.getRolByPlayerOffline(offlinePromoter);
        int pesoRolTarget = repository.getRolByPlayerOffline(target).peso;


        if (promoterRole.peso == pesoRolTarget + 1){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_MAX_PROMOTE
            );
        }
        if (pesoRolTarget > promoterRole.peso){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_PROMOTE
            );
        }

        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePromoter).get().getFactionID()).get();

        return faction;

    }
    public Faction validateDemote(Player demoter, OfflinePlayer target){
        OfflinePlayer offlineDemoter = Bukkit.getOfflinePlayer(demoter.getUniqueId());
        if (target == null){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_EXITS
            );
        }

        validatePlayerInFaction(offlineDemoter.getUniqueId());
        validatePlayerInFaction(target.getUniqueId());

        if (offlineDemoter.getUniqueId().equals(target.getUniqueId())){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_AUTO_DEMOTE
            );
        }
        if (!(repository.isMembersEqualsFaction(offlineDemoter,target))){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_INEQUALSFACTION
            );
        }
        //posible existencia del jugador, pero podria estar desconectado evaluar eso entodos los comandos

        if (!(repository.isMemberRol(offlineDemoter, RolesFaction.LEADER) || repository.isMemberRol(offlineDemoter, RolesFaction.CO_LEADER))){
            throw new ExceptionFaction(
                    FactionPermissionError.INSUFFICIENT_RANK
            );
        }

        RolesFaction demoterRole = repository.getRolByPlayerOffline(offlineDemoter);
        int pesoRolTarget = repository.getRolByPlayerOffline(target).peso;
        if (repository.getRolByPlayerOffline(target) == RolesFaction.LEADER){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NOLEADER_DEMOTE
            );
        }
        if (RolesFaction.MEMBER.peso == pesoRolTarget){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_MAX_DEMOTE
            );
        }

        if (pesoRolTarget > demoterRole.peso){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_PROMOTE
            );
        }

        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlineDemoter).get().getFactionID()).get();

        return faction;
    }
    public Faction validateSetLeader(Player leader, OfflinePlayer newLeader){
        OfflinePlayer offlineLeader = Bukkit.getOfflinePlayer(leader.getUniqueId());
        if (newLeader == null){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NO_EXITS
            );
        }

        validatePlayerInFaction(offlineLeader.getUniqueId());
        validatePlayerInFaction(leader.getUniqueId());

        if (offlineLeader.getUniqueId().equals(newLeader.getUniqueId())){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_AUTO_SETLEADER
            );
        }
        if (!(repository.isMembersEqualsFaction(offlineLeader,newLeader))){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_INEQUALSFACTION
            );
        }
        if (repository.getRolByPlayerOffline(newLeader) != RolesFaction.CO_LEADER){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NOMAXROL
            );
        }
        if (repository.getRolByPlayerOffline(offlineLeader) != RolesFaction.LEADER){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOTLEADER
            );
        }
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlineLeader).get().getFactionID()).get();

        return faction;

    }
    public Faction validateWand(Player p){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
        validatePlayerInFaction(offlinePlayer.getUniqueId());
        if (repository.getRolByPlayerOffline(offlinePlayer) != RolesFaction.LEADER){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOTLEADER
            );
        }
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();
        if (managerRegion.exists(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_EXIST_CLAIM
            );
        }
        if (p.getInventory().contains(Wand.create())){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_HAVE_WANDCLAIM
            );
        }
        if (offlinePlayer.isOnline()){
            p.getInventory().addItem(Wand.create());
        }

        return null;
    }
    public Faction validateSetHome(Player p, HomeTeleportService homeTeleportService){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
        validatePlayerInFaction(offlinePlayer.getUniqueId());
        if (!offlinePlayer.isOnline()){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOTONLINE
            );
        }

        if (repository.getRolByPlayerOffline(offlinePlayer) != RolesFaction.LEADER){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOTLEADER
            );
        }
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();
        List<FactionMember> factionMembers = FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId());
        for (FactionMember factionMember: factionMembers){
            if (homeTeleportService.isPending(factionMember.getPlayerID())){
                throw new ExceptionFaction(
                        FactionBusinessError.PLAYER_IN_TP
                );
            }
        }
        if (!managerRegion.exists(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NOEXIST_CLAIM
            );
        }
        if (!repository.isDtrMax(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_MAXDTR
            );
        }

        if (!managerRegion.isLocationRegion(p.getLocation(),faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.PLAYER_NOT_INREGIONFACTION
            );
        }
        return faction;


    }
    public Faction validateHome(Player p){
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(p.getUniqueId());
        validatePlayerInFaction(offlinePlayer.getUniqueId());
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(offlinePlayer).get().getFactionID()).get();

        if (!managerRegion.exists(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NOEXIST_CLAIM
            );
        }
        if (!managerRegion.isRegionHome(faction)){
            throw new ExceptionFaction(
                    FactionBusinessError.FACTION_NO_HOME
            );
        }
        return  faction;


    }

    private void validateName(String name) {

        if (name == null || name.isBlank()) {
            throw new ExceptionFaction(
                    FactionBusinessError.INVALID_NAME
            );
        }

        if (name.length() < 3 || name.length() > 16) {
            throw new ExceptionFaction(
                    FactionBusinessError.INVALID_NAME
            );
        }

        if (!name.matches("[a-zA-Z0-9_]+")) {
            throw new ExceptionFaction(
                    FactionBusinessError.INVALID_NAME
            );
        }
    }
}
