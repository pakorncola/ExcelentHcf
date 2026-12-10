package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.Economy.DepositAmount;
import pk.cola.excelentHcf.Economy.DepositArgument;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

public class FactionDepositCommand {
    public static CommandAPICommand depositFactionCommand(){
        return new CommandAPICommand("deposit")

                .withArguments(new DepositArgument("cantidad"))
                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER),
                            () -> {
                                DepositAmount amount = (DepositAmount) args.get("cantidad");
                                ExcelentHcf.getAplicationFaction().factionDeposit(player,amount);


                            }
                    );

                });
    }
}
