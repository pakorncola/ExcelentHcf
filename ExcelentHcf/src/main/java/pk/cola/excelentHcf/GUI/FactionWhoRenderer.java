package pk.cola.excelentHcf.GUI;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import pk.cola.excelentHcf.Comandos.Faction.FactionWhoData;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Hooks.VaultHook;
import pk.cola.excelentHcf.Servicios.DtrRegenerationService;

import java.util.ArrayList;

public final class FactionWhoRenderer {
    private static final FactionWhoRenderer instance = new FactionWhoRenderer();
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();
    private FactionWhoRenderer(){

    }
    public static FactionWhoRenderer getInstance(){
        return instance;
    }

    public void send(
            CommandSender sender,
            FactionWhoData data
    ) {

        Faction faction = data.getFaction();
        FactionDtr dtr = data.getDtr();
        ArrayList<FactionMember> members = data.getMembers();

        sender.sendMessage(
                "§8§m--------------------------------"
        );

        sender.sendMessage(
                "§6Faction: §f" + faction.getNombreGUI()
        );

        sender.sendMessage(
                "§7ID: §f" + faction.getId()
        );

        sender.sendMessage(
                "§7DTR: §f" + dtr.getDtr() + " §7/§f " + (config.getFaction().getDtr().getPorMiembro() * members.size()+ config.getFaction().getDtr().getInicial())
        );
        sender.sendMessage(
                "§7Faction Money: §f" + faction.getMoneyFaction()
        );

        sender.sendMessage(
                "§7Members: §f" + data.getMembers().size()
        );

        sender.sendMessage("");

        sender.sendMessage("§eMembers:");

        for (FactionMember member : members) {

            OfflinePlayer player =
                    Bukkit.getOfflinePlayer(
                            member.getPlayerID()
                    );

            String playerName =
                    player.getName() != null
                            ? player.getName()
                            : member.getPlayerID().toString();

            sender.sendMessage(
                    " §7- §f"
                            + playerName
                            + " §8[§e"
                            + member.getRol()
                            + "§8]"
            );
        }
        sender.sendMessage("§7Is Raid: §f" + dtr.getRaid());
        sender.sendMessage("§eTimeToRegen: " + ExcelentHcf.getDtrRegenerationService().getTimeUntilRegeneration(faction.getId()));
        sender.sendMessage("§eTimeRegenDtr: " + ExcelentHcf.getDtrRegenerationService().getTimeUntilNextRegen(faction.getId()));

        sender.sendMessage(
                "§8§m--------------------------------"
        );
    }
}
