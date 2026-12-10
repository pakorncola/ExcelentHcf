package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;

public class FactionClaimCommand {
    public static CommandAPICommand claimFactionCommand(){
        return new CommandAPICommand("claim")

                .executesPlayer((player, arg) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                ExcelentHcf.getAplicationFaction().claimWand(player);

                            }
                    );

                });
    }
}
