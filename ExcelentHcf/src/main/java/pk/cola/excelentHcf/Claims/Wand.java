package pk.cola.excelentHcf.Claims;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;

import java.util.List;

public class Wand {
    private static NamespacedKey key;
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();

    private Wand() {}

    public static void init(Plugin plugin) {
        key = new NamespacedKey(plugin, "claim_wand");
    }

    public static ItemStack create() {

        if (key == null) {
            throw new IllegalStateException("Wand.init(plugin) no ha sido llamado.");
        }

        ItemStack item = new ItemStack(Material.COPPER_HOE);

        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("§6Claim Wand"));
        meta.setUnbreakable(true);

        int minArea = config.getFaction().getClaim().getMinClaimBlocksArea();
        int maxArea = config.getFaction().getClaim().getMaxClaimBlocksArea();

        int minSide1 = config.getFaction().getClaim().getSide().getMinSide1();
        int maxSide1 = config.getFaction().getClaim().getSide().getMaxSide1();

        int minSide2 = config.getFaction().getClaim().getSide().getMinSide2();
        int maxSide2 = config.getFaction().getClaim().getSide().getMaxSide2();
        int separacionClaims = config.getFaction().getClaim().getSeparationClaimsBlocks();

        meta.lore(List.of(
                Component.text(""),
                Component.text("§eClick izquierdo§7: Primera posición"),
                Component.text("§eClick derecho§7: Segunda posición"),
                Component.text("§eClick derecho al aire§7: Claimear"),
                Component.text(""),
                Component.text("§c⚠ Requisitos"),
                Component.text(" §7• Área mínima: §f" + minArea + " §7bloques"),
                Component.text(" §7• Área máxima: §f" + maxArea + " §7bloques"),
                Component.text(" §7• Ancho: §f" + minSide1 + " §7- §f" + maxSide1 + " §7bloques"),
                Component.text(" §7• Largo: §f" + minSide2 + " §7- §f" + maxSide2 + " §7bloques"),
                Component.text(" §7• Debe haber §f"+separacionClaims+" bloques§7 de separación"),
                Component.text("   §7respecto a cualquier otro claim.")
        ));

        meta.getPersistentDataContainer().set(
                key,
                PersistentDataType.BYTE,
                (byte) 1
        );

        item.setItemMeta(meta);

        return item;
    }

    public static boolean isClaimWand(ItemStack item) {

        if (key == null || item == null || !item.hasItemMeta()) {
            return false;
        }

        return item.getItemMeta()
                .getPersistentDataContainer()
                .has(key, PersistentDataType.BYTE);
    }
}
