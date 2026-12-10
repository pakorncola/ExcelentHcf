package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;

public class FactionCreateCommand {
    public static CommandAPICommand createFactionCommand(){
        return new CommandAPICommand("create")

                .withArguments(
                        new StringArgument("nombre")
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                String name = args.getUnchecked("nombre");

                                Faction faction = ExcelentHcf.getAplicationFaction().factionCreate(Bukkit.getOfflinePlayer(player.getUniqueId()), name);

                                player.sendMessage("§aFaction §f" + faction.getNombreGUI() + " §acreada correctamente.");
                            }
                    );

        });
    }
}
