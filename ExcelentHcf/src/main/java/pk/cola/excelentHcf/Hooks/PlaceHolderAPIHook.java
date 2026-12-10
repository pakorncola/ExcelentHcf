package pk.cola.excelentHcf.Hooks;

import github.scarsz.discordsrv.hooks.PlaceholderAPIExpansion;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import me.clip.placeholderapi.expansion.Relational;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Memory.PlayerClassMemory;
import pk.cola.excelentHcf.Servicios.HomeTeleportService;

import java.util.*;

public class PlaceHolderAPIHook extends PlaceholderExpansion implements Relational {
    private final HomeTeleportService homeTeleportService;

    private PlaceHolderAPIHook(HomeTeleportService homeTeleportService) {
        this.homeTeleportService = homeTeleportService;
    }


    @Override
    public @NotNull String getIdentifier() {
        return "hcf";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Pakorncola";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }
    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params){
        if (params.equalsIgnoreCase("player_class")){
            switch (String.valueOf(PlayerClassMemory.instance().getMemberId(player.getUniqueId()).get().getClassId())){
                case "diamond": return "1";
                default: return "0";
            }
        }


        Optional<FactionMember> factionMember = FactionMemberMemory.getInstance().getMemberPlayer(player);
        if (factionMember.isPresent()){
            Faction faction = FactionMemory.getInstance().getFactionbyId(factionMember.get().getFactionID()).get();
            if (params.equalsIgnoreCase("faction_name")){
                return faction.getNombreGUI();
            }
            if (params.equalsIgnoreCase("player_isTpHome")){
                return String.valueOf(homeTeleportService.isPending(player.getUniqueId()));
            }
            if (params.equalsIgnoreCase("player_tpTimeHome")){
                return String.valueOf(homeTeleportService.getTimeToTeleport(player.getUniqueId()));
            }
            if (params.contains("faction_member_")){
                String indexString = params.substring("faction_member_".length());
                int index;
                try {
                    index = Integer.parseInt(indexString);
                } catch (NumberFormatException exception) {
                    return "None";
                }
                if (index < 1) {
                    return "None";
                }

                ArrayList<FactionMember> factionMembers = FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId());
                if (index > factionMembers.size()-1){
                    return "None";
                }


                return Bukkit.getOfflinePlayer(factionMembers.get(index).getPlayerID()).getName().toString();

            }

            return "None";
        }
        return "SinFaction";


        /*if (player != null && player.isOnline()){
            Player onlinePlayer = player.getPlayer();


        }*/
        
    }

    @Override
    public String onPlaceholderRequest(Player one, Player two, String identifier) {

        return null; //
    }

    public static void registerPapiHook(HomeTeleportService homeTeleportService){
        new PlaceHolderAPIHook(homeTeleportService).register();
    }
}
