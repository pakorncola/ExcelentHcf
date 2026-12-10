package pk.cola.excelentHcf.Comandos.Faction.User;

import dev.jorel.commandapi.CommandAPICommand;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.Faction.User.SubComands.*;
import pk.cola.excelentHcf.ExcelentHcf;

public class FactionUserCommand {

    public static void register() {
        new CommandAPICommand("f")
                .withAliases("faction")
                .withPermission(FactionCommandType.USER.toString())

                //.executesPlayer(this::help)

                .withSubcommand(FactionCreateCommand.createFactionCommand())
                .withSubcommand(FactionWhoCommand.whoFactionCommand())
                .withSubcommand(FactionInviteCommand.inviteFactionCommand())
                .withSubcommand(FactionAcceptCommand.acceptFactionCommand())
                .withSubcommand(FactionLeaveCommand.leaveFactionCommand())
                .withSubcommand(FactionKickCommand.kickFactionCommand())
                .withSubcommand(FactionDisbandCommand.disbandFactionCommand())
                .withSubcommand(FactionDepositCommand.depositFactionCommand())
                .withSubcommand(FactionWithdrawCommand.withDrawFactionCommand())
                .withSubcommand(FactionPromoteCommand.promoteFactionCommand())
                .withSubcommand(FactionDemoteCommand.demoteFactionCommand())
                .withSubcommand(FactionSetLeaderCommand.setLeaderFactionCommand())
                .withSubcommand(FactionClaimCommand.claimFactionCommand())
                .withSubcommand(FactionSetHomeCommand.setHomeFactionCommand())
                .withSubcommand(FactionHomeCommand.homeFactionCommand())
                .register(ExcelentHcf.getInstance());

    }
}
