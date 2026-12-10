package pk.cola.excelentHcf.CustomPotions;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public final class CustomPotionEffectListener implements Listener {

    private final CustomPotionEffectManager effectManager;

    public CustomPotionEffectListener(
            CustomPotionEffectManager effectManager
    ) {
        this.effectManager = effectManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        effectManager.removeAll(
                event.getPlayer().getUniqueId(),
                CustomPotionEffectHandler.RemovalReason.DISCONNECT
        );
    }
}
