package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;

public class FactionHomeCommand {
    public static CommandAPICommand homeFactionCommand(){
        return new CommandAPICommand("home")

                .executesPlayer((player, arg) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                ExcelentHcf.getAplicationFaction().factionHome(player);

                            }
                    );

                });
    }
}
