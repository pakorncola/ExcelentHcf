package pk.cola.excelentHcf.Comandos.Faction.User.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Faction.InvitationManager;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class FactionKickCommand {
    public static CommandAPICommand kickFactionCommand(){
        return new CommandAPICommand("kick")

                .withArguments(
                        new StringArgument("member")
                                .replaceSuggestions(
                                        ArgumentSuggestions.strings(info -> {

                                            if (!(info.sender() instanceof Player player)) {
                                                return new String[0];
                                            }

                                            FactionMemberMemory memberMemory = FactionMemberMemory.getInstance();
                                            Optional<FactionMember> selfMember = memberMemory.getMemberPlayer(player);
                                            if (selfMember.isEmpty()) {
                                                return new String[0];
                                            }

                                            Optional<Faction> factionOpt = FactionMemory.getInstance()
                                                    .getFactionbyId(selfMember.get().getFactionID());

                                            if (factionOpt.isEmpty()) {
                                                return new String[0];
                                            }

                                            UUID selfUuid = player.getUniqueId();

                                            return memberMemory.getMembersByFactionId(factionOpt.get().getId())
                                                    .stream()
                                                    .map(FactionMember::getPlayerID)
                                                    .filter(uuid -> !uuid.equals(selfUuid))             // opcional: excluirse a sí mismo
                                                    .map(uuid -> Bukkit.getOfflinePlayer(uuid).getName()) // UUID → String
                                                    .filter(Objects::nonNull)                           // descartar nulls
                                                    .filter(name -> !name.equalsIgnoreCase(player.getName())) // excluirse por nombre (por si acaso)
                                                    .toArray(String[]::new);
                                        })
                                )
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.USER), () -> {
                                String name = args.get("member").toString();
                                OfflinePlayer target = Bukkit.getOfflinePlayer(name);

                                ExcelentHcf.getAplicationFaction().factionKick(player,target);

                            }
                    );

                });
    }
}
