package pk.cola.excelentHcf.Eventos;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import pk.cola.excelentHcf.Classes.ClassArmorService;
import pk.cola.excelentHcf.Classes.ClassAttributeService;
import pk.cola.excelentHcf.Classes.PlayerClassService;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Memory.PlayerClassMemory;
import pk.cola.excelentHcf.Player.PlayerClassData;
import pk.cola.excelentHcf.Servicios.FactionStorageService;
import pk.cola.excelentHcf.Storage.FactionStorage;

import java.util.*;
import java.util.stream.Collectors;


public class ClasesEvents implements Listener {
    private final JavaPlugin plugin;
    private final ClassArmorService armorService;
    private final ClassAttributeService classAttributeService;
    private final FactionStorage factionStorage;

    public ClasesEvents(JavaPlugin plugin, ClassArmorService armorService, ClassAttributeService classAttributeService, FactionStorage factionStorage) {
        this.plugin = plugin;
        this.armorService = armorService;
        this.classAttributeService = classAttributeService;
        this.factionStorage = factionStorage;
    }

    @EventHandler
    public void JoinEvent(PlayerJoinEvent event){
        Player player = event.getPlayer();
        if (!player.hasPlayedBefore()) {
            PlayerClassData playerClassData = PlayerClassData.create(player.getUniqueId());
            PlayerClassMemory.instance().addMemberClass(playerClassData);
            try {
                ExcelentHcf.getFactionStorage().playerClasses().save(player.getName(),playerClassData);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            return;
        }

        if (PlayerClassMemory.instance().getMemberId(player.getUniqueId()).isEmpty()){
            PlayerClassData playerClassData = PlayerClassData.create(player.getUniqueId());
            PlayerClassMemory.instance().addMemberClass(playerClassData);
            try {
                ExcelentHcf.getFactionStorage().playerClasses().save(player.getName(),playerClassData);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

       initializePlayer(event.getPlayer());

    }
    @EventHandler
    public void onQuit(org.bukkit.event.player.PlayerQuitEvent event) {

    }


    @EventHandler
    public void onEquipmentChange(PlayerArmorChangeEvent event) {
        Player player = event.getPlayer();
        updateArmorSet(player, event);

    }

    private void updateArmorSet(Player player, PlayerArmorChangeEvent  e ) {

        //validar el set pero tambien si un aliado tiene el set ya puesto

        Material oldArmorPiece = e.getOldItem().getType();
        Material newArmorPiece = e.getNewItem().getType();

        if (oldArmorPiece.equals(newArmorPiece)) return;



        String classIdNew = armorService.getArmorSetId(newArmorPiece);

        String currentClassId = PlayerClassMemory.instance()
                .getMemberClassPlayer(player)
                .get()
                .getClassId();

        if (Objects.equals(classIdNew, currentClassId)) {
            return;
        }


        String classId = armorService.getEquippedSetId(player);

        // Si no tiene clase, no puede activar un set de clase.
        String newSet = classId != null
                && armorService.hasFullSet(player, classId)
                ? classId
                : null;

        PlayerClassData data = PlayerClassMemory.instance()
                .getMemberClassPlayer(player)
                .orElse(null);

        if (data == null) {
            return;
        }
        boolean hadArmorSet = data.isArmorSetEquipped();

        if (newSet != null) {
            if (FactionMemberMemory.getInstance().getMemberPlayer(player).isPresent()){
                player.sendMessage("tienes faction");
                Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(player).get().getFactionID()).get();
                PlayerClassMemory playerClassMemory = PlayerClassMemory.instance();


                for (FactionMember member: FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId())){
                    if (member.getPlayerID().equals(player.getUniqueId())) continue;
                    if (Bukkit.getOfflinePlayer(member.getPlayerID()).isOnline()){
                        player.sendMessage("tienes miembros");
                        PlayerClassData memberDataClass = playerClassMemory.getMemberId(member.getPlayerID()).get();
                        if (memberDataClass.getClassId() == null)continue;
                        if (memberDataClass.isArmorSetEquipped() && memberDataClass.getClassId().equalsIgnoreCase(newSet)){
                            player.sendMessage(
                                    "Un miembro tuyo ya tiene esta clase equipada"
                            );
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(null);
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(false);
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassValid(false);
                            PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
                            try {
                                factionStorage.playerClasses().save(player.getName(),playerClassData);
                            } catch (Exception ex) {
                                throw new RuntimeException(ex);
                            }
                            classAttributeService.removeManagedModifiers(player);
                            return;
                        }
                    }
                };
            }

            player.sendMessage(
                    "§aHas equipado el set completo de §e"
                            + newSet + "§a."
            );
        }else {

            if (!hadArmorSet) {
                return;
            }


            player.sendMessage(
                    "Has Descequipado el set completo"
            );
            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(null);
            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(false);
            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassValid(false);
            PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
            try {
                factionStorage.playerClasses().save(player.getName(),playerClassData);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            classAttributeService.removeManagedModifiers(player);

            return;
        }
        classAttributeService.apply(player,classId);
        PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(classId);
        PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(true);
        PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassValid(true);
        PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
        try {
            factionStorage.playerClasses().save(player.getName(),playerClassData);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }


    }

    public void initializePlayer(Player player) {
        classAttributeService.removeManagedModifiers(player);
        //validar el set pero tambien si un aliado tiene el set ya puesto
        String classId = armorService.getEquippedSetId(player);

        PlayerClassData data = PlayerClassMemory.instance()
                .getMemberClassPlayer(player)
                .orElse(null);

        if (data == null) {
            return;
        }

        boolean hadArmorSet = data.isArmorSetEquipped();
        // Si no tiene clase, no puede activar un set de clase.
        String newSet = classId != null
                && armorService.hasFullSet(player, classId)
                ? classId
                : null;
        if (newSet != null) {
            if (FactionMemberMemory.getInstance().getMemberPlayer(player).isPresent()){
                Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(player).get().getFactionID()).get();
                PlayerClassMemory playerClassMemory = PlayerClassMemory.instance();
                for (FactionMember member: FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId())){
                    if (member.getPlayerID().equals(player.getUniqueId())) continue;
                    if (Bukkit.getOfflinePlayer(member.getPlayerID()).isOnline()){
                        player.sendMessage("tienes miembros");
                        PlayerClassData memberDataClass = playerClassMemory.getMemberId(member.getPlayerID()).get();
                        if (memberDataClass.getClassId() == null)continue;
                        if (memberDataClass.isArmorSetEquipped() && memberDataClass.getClassId().equalsIgnoreCase(newSet)){
                            player.sendMessage(
                                    "Un miembro tuyo ya tiene esta clase equipada"
                            );
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(null);
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(false);
                            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassValid(false);
                            PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
                            try {
                                factionStorage.playerClasses().save(player.getName(),playerClassData);
                            } catch (Exception ex) {
                                throw new RuntimeException(ex);
                            }
                            classAttributeService.removeManagedModifiers(player);
                            return;
                        }
                    }
                };
            }

            player.sendMessage(
                    "§aHas equipado el set completo de §e"
                            + newSet + "§a."
            );
        }else {

            if (!hadArmorSet) {
                return;
            }


            player.sendMessage(
                    "Has Descequipado el set completo"
            );
            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(null);
            PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(false);
            PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
            try {
                factionStorage.playerClasses().save(player.getName(),playerClassData);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            classAttributeService.removeManagedModifiers(player);

            return;
        }
        classAttributeService.apply(player,classId);
        PlayerClassMemory.instance().getMemberClassPlayer(player).get().setClassId(classId);
        PlayerClassMemory.instance().getMemberClassPlayer(player).get().setArmorSetEquipped(true);
        PlayerClassData playerClassData = PlayerClassMemory.instance().getMemberClassPlayer(player).get();
        try {
            factionStorage.playerClasses().save(player.getName(),playerClassData);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }


    }



}
