package pk.cola.excelentHcf.Comandos.Faction.Admin.SubComands;

import dev.jorel.commandapi.CommandAPICommand;
import dev.jorel.commandapi.arguments.ArgumentSuggestions;
import dev.jorel.commandapi.arguments.StringArgument;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Comandos.Faction.FactionCommandType;
import pk.cola.excelentHcf.Comandos.FactionCommandContext;
import pk.cola.excelentHcf.Comandos.FactionCommandExecutor;
import pk.cola.excelentHcf.CustomPotions.CustomPotionEffectManager;
import pk.cola.excelentHcf.CustomPotions.CustomPotionEffectType;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

public class ApplyCustomEffect {

    public static CommandAPICommand applyCustomEffectCommand(){
        return new CommandAPICommand("effectcustom")

                .withArguments(
                        new StringArgument("player")
                                .replaceSuggestions(ArgumentSuggestions.strings(info ->
                                        Bukkit.getOnlinePlayers().stream()
                                                .map(Player::getName)
                                                .toArray(String[]::new)
                                )),
                        new StringArgument("effect")
                                .replaceSuggestions(ArgumentSuggestions.strings(info -> {
                                    CustomPotionEffectManager manager = ExcelentHcf.getInstance().getCustomPotionEffectManager();
                                    return manager.getRegisteredKeys().stream()
                                            .map(NamespacedKey::getKey) // ⬅️ Solo "damage_projectil", sin "excelenthcf:"
                                            .toArray(String[]::new);
                                }))
                )

                .executesPlayer((player, args) -> {

                    FactionCommandExecutor.execute(
                            FactionCommandContext.player(player, FactionCommandType.ADMIN),
                            () -> {
                                String targetName = (String) args.get("player");
                                Player target = Bukkit.getPlayer(targetName);

                                if (target == null) {
                                    player.sendMessage("§cEl jugador especificado no está conectado.");
                                    return;
                                }

                                // 2. Obtener y parsear la clave del efecto
                                String effectKeyString = (String) args.get("effect");
                                NamespacedKey key = new NamespacedKey(ExcelentHcf.getInstance(), effectKeyString);

                                // 3. Obtener el Manager y el Tipo de efecto
                                CustomPotionEffectManager manager = ExcelentHcf.getCustomPotionEffectManager();
                                CustomPotionEffectType effectType = manager.getType(key);

                                if (effectType == null) {
                                    player.sendMessage("§cEse efecto no está registrado.");
                                    return;
                                }

                                ExcelentHcf.getCustomPotionEffectManager().apply(
                                        player,
                                        key,
                                        1,
                                        20 * 10
                                );
                            }
                    );

                });
    }
}
