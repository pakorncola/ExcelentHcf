package pk.cola.excelentHcf.Comandos.Faction.Admin;

import dev.jorel.commandapi.CommandAPICommand;
import pk.cola.excelentHcf.Comandos.Faction.Admin.SubComands.ApplyCustomEffect;
import pk.cola.excelentHcf.Comandos.Faction.Admin.SubComands.FactionRemoveCommand;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.Faction.User.SubComands.FactionCreateCommand;
import pk.cola.excelentHcf.ExcelentHcf;

public class FactionAdminCommand {
    public static void register() {
        new CommandAPICommand("fAdmin")
                .withAliases("factionAdmin")
                .withPermission(FactionCommandType.ADMIN.toString())
                //.executesPlayer(this::help)

                .withSubcommand(FactionRemoveCommand.removeFactionCommand())
                .withSubcommand(ApplyCustomEffect.applyCustomEffectCommand())
                .register(ExcelentHcf.getInstance());

    }
}
