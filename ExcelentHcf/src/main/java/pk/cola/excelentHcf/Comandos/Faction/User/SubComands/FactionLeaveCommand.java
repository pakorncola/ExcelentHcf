package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import pk.cola.excelentHcf.Aplicaciones.ApplicationFaction;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;

public class FactionLeaveCommand {
    public static CommandAPICommand leaveFactionCommand(){
        return new CommandAPICommand("leave")

                .executesPlayer((player, arg) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                ExcelentHcf.getAplicationFaction().factionLeave(player);

                            }
                    );

                });
    }
}
