package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.util.Optional;


public class FactionWhoCommand {
    public static CommandAPICommand whoFactionCommand() {

        return new CommandAPICommand("who")
                .withOptionalArguments(
                        new StringArgument("faction")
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
                            FactionCommandContext.player(
                                    player,
                                    FactionCommandType.USER
                            ),
                            () -> {

                                String factionName = (String) args.getOptional("faction").orElse(null);
                                ExcelentHcf.getAplicationFaction().whoFaction(
                                        player,
                                        factionName
                                );
                            }
                    );
                });
    }
}
