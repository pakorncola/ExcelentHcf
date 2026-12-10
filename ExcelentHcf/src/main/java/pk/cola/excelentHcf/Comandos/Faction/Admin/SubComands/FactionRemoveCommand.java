package pk.cola.excelentHcf.Comandos.Faction.Admin.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

public class FactionRemoveCommand {
    public static CommandAPICommand removeFactionCommand(){
        return new CommandAPICommand("remove")

                .withArguments(
                        new StringArgument("nombre")
                                .replaceSuggestions(
                                        ArgumentSuggestions.strings(info -> {

                                            return FactionMemory
                                                    .getInstance()
                                                    .getFactionSet()
                                                    .stream()
                                                    .map(Faction::getNombreGUI)
                                                    .toArray(String[]::new);
                                        })
                                )
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.ADMIN),
                            () -> {
                                String name = args.getUnchecked("nombre");
                                ExcelentHcf.getAplicationFaction().factionForceRemove(name, player);

                                player.sendMessage("§aFaction §f" + name + " §aSe elimino correctamente.");
                            }
                    );

                });
    }
}
