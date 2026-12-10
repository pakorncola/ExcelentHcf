package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.Economy.DepositAmount;
import pk.cola.excelentHcf.Economy.DepositArgument;
import pk.cola.excelentHcf.ExcelentHcf;

public class FactionWithdrawCommand {
    public static CommandAPICommand withDrawFactionCommand(){
        return new CommandAPICommand("withdraw")

                .withArguments(new DepositArgument("cantidad"))
                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER),
                            () -> {
                                DepositAmount amount = (DepositAmount) args.get("cantidad");
                                ExcelentHcf.getAplicationFaction().factionWithDraw(player,amount);


                            }
                    );

                });
    }
}
