package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.FactionInvitation;
import pk.cola.excelentHcf.Faction.InvitationManager;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.util.UUID;

public class FactionAcceptCommand {
    public static CommandAPICommand acceptFactionCommand(){
        return new CommandAPICommand("accept")

                .withArguments(
                        new StringArgument("faction")
                                .replaceSuggestions(
                                        ArgumentSuggestions.strings(info -> {

                                            if (!(info.sender() instanceof Player player)) {
                                                return new String[0];
                                            }

                                            UUID playerId = player.getUniqueId();

                                            return InvitationManager
                                                    .getPendingInvites(playerId)
                                                    .stream()
                                                    .map(Faction::getNombreGUI)
                                                    .toArray(String[]::new);
                                        })
                                )
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                String factionName = args.get("faction").toString();
                                ExcelentHcf.getAplicationFaction().factionAccept(player,factionName);

                            }
                    );

                });
    }
}
