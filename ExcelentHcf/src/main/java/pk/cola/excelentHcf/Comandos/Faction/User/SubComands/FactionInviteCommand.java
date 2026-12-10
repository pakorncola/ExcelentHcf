package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.EntitySelectorArgument;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

public class FactionInviteCommand {
    public static CommandAPICommand inviteFactionCommand(){
        return new CommandAPICommand("invite")

                .withArguments(
                        new EntitySelectorArgument.OnePlayer("jugador")
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                Player target = (Player) args.get("jugador");
                                ExcelentHcf.getAplicationFaction().factionInvite(player,target);

                                player.sendMessage("§aHas invitado a §f" + target.getName() + " §acorrectamente.");
                            }
                    );

                });
    }
}
