package pk.cola.excelentHcf.CustomPotions;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class PotionsCustom {

    public static void  registryAllPotionsCustom(JavaPlugin plugin, CustomPotionEffectManager customPotionEffectManager){
        registerDamageProyectilPotionEffects(plugin,customPotionEffectManager);
        registerResistenceProyectilPotionEffects(plugin,customPotionEffectManager);
    }

    private static void registerDamageProyectilPotionEffects(JavaPlugin plugin, CustomPotionEffectManager customPotionEffectManager) {
        NamespacedKey key = new NamespacedKey(plugin, "damage_proyectil");

        CustomPotionEffectType damageProyectilPotionEffects = new CustomPotionEffectType(
                key,
                20 * 15, // 15 segundos
                40,      // Intervalo de 2 segundos
                new CustomPotionEffectHandler() {

                    @Override
                    public void onApply(ActiveCustomPotionEffect effect) {
                        Player player = effect.getPlayer();


                        if (player != null) {
                            player.sendMessage("Presicion aplicada!");
                        }
                    }

                    @Override
                    public void onInterval(ActiveCustomPotionEffect effect) {

                    }

                    @Override
                    public void onExpire(ActiveCustomPotionEffect effect) {
                        Player player = effect.getPlayer();

                        if (player != null) {
                            player.sendMessage("Presicion finalizada!");
                        }
                    }

                    @Override
                    public void onRemove(
                            ActiveCustomPotionEffect effect,
                            RemovalReason reason
                    ) {
                        // Limpiar aquí cualquier estado auxiliar del efecto.
                        // No es necesario si el efecto no mantiene estado externo.
                    }
                }
        );

        customPotionEffectManager.register(damageProyectilPotionEffects);
    }
    private static void registerResistenceProyectilPotionEffects(JavaPlugin plugin, CustomPotionEffectManager customPotionEffectManager) {
        NamespacedKey key = new NamespacedKey(plugin, "resistence_proyectil");

        CustomPotionEffectType resistenceProyectilPotionEffects = new CustomPotionEffectType(
                key,
                20 * 15, // 15 segundos
                40,      // Intervalo de 2 segundos
                new CustomPotionEffectHandler() {

                    @Override
                    public void onApply(ActiveCustomPotionEffect effect) {
                        Player player = effect.getPlayer();


                        if (player != null) {
                            player.sendMessage("Coraza aplicada!");
                        }
                    }

                    @Override
                    public void onInterval(ActiveCustomPotionEffect effect) {

                    }

                    @Override
                    public void onExpire(ActiveCustomPotionEffect effect) {
                        Player player = effect.getPlayer();

                        if (player != null) {
                            player.sendMessage("Coraza finalizada!");
                        }
                    }

                    @Override
                    public void onRemove(
                            ActiveCustomPotionEffect effect,
                            RemovalReason reason
                    ) {
                        // Limpiar aquí cualquier estado auxiliar del efecto.
                        // No es necesario si el efecto no mantiene estado externo.
                    }
                }
        );

        customPotionEffectManager.register(resistenceProyectilPotionEffects);
    }
}
