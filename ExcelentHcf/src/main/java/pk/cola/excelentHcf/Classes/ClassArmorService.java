package pk.cola.excelentHcf.Classes;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public final class ClassArmorService {

    private final NamespacedKey armorSetKey;

    private final Map<String, Material[]> armorSets = Map.of(
            "diamond", new Material[]{
                    Material.DIAMOND_HELMET,
                    Material.DIAMOND_CHESTPLATE,
                    Material.DIAMOND_LEGGINGS,
                    Material.DIAMOND_BOOTS
            },
            "rogue", new Material[]{
                    Material.CHAINMAIL_HELMET,
                    Material.CHAINMAIL_CHESTPLATE,
                    Material.CHAINMAIL_LEGGINGS,
                    Material.CHAINMAIL_BOOTS
            },
            "archer", new Material[]{
                    Material.LEATHER_HELMET,
                    Material.LEATHER_CHESTPLATE,
                    Material.LEATHER_LEGGINGS,
                    Material.LEATHER_BOOTS
            },
            "miner", new Material[]{
                    Material.IRON_HELMET,
                    Material.IRON_CHESTPLATE,
                    Material.IRON_LEGGINGS,
                    Material.IRON_BOOTS
            },
            "bard", new Material[]{
                    Material.GOLDEN_HELMET,
                    Material.GOLDEN_CHESTPLATE,
                    Material.GOLDEN_LEGGINGS,
                    Material.GOLDEN_BOOTS
            },
            "mage", new Material[]{
                    Material.COPPER_HELMET,
                    Material.COPPER_CHESTPLATE,
                    Material.COPPER_LEGGINGS,
                    Material.COPPER_BOOTS
            },
            "ninja", new Material[]{
                    Material.NETHERITE_HELMET,
                    Material.NETHERITE_CHESTPLATE,
                    Material.NETHERITE_LEGGINGS,
                    Material.NETHERITE_BOOTS
            }
    );

    public ClassArmorService(JavaPlugin plugin) {
        this.armorSetKey = new NamespacedKey(plugin, "armor-set");
    }

    public boolean hasFullSet(Player player, String classId) {
        PlayerInventory inventory = player.getInventory();
        ItemStack[] armor = inventory.getArmorContents();

        // getArmorContents(): botas, pantalones, pechera, casco.
        if (armor.length != 4) {
            return false;
        }

        Material[] required = armorSets.get(classId.toLowerCase());

        if (required == null) {
            return false;
        }

        // required está ordenado: casco, pechera, pantalones, botas.
        for (int slot = 0; slot < 4; slot++) {
            ItemStack item = armor[3 - slot];

            if (item == null || item.getType() != required[slot]) {
                return false;
            }
        }

        return true;
    }
    public String getEquippedSetId(Player player) {
        ItemStack[] armor = player.getInventory().getArmorContents();

        for (Map.Entry<String, Material[]> entry : armorSets.entrySet()) {
            Material[] required = entry.getValue();

            // armorContents: botas, pantalones, pechera, casco.
            if (matches(armor[3], required[0])
                    && matches(armor[2], required[1])
                    && matches(armor[1], required[2])
                    && matches(armor[0], required[3])) {
                return entry.getKey();
            }
        }

        // Añadir aquí la detección de mage si utiliza piezas personalizadas.
        return null;
    }

    private boolean matches(ItemStack item, Material expected) {
        return item != null && item.getType() == expected;
    }
    public String getArmorSetId(Material material) {
        if (material == null) {
            return null;
        }

        for (Map.Entry<String, Material[]> entry : armorSets.entrySet()) {
            for (Material armorPiece : entry.getValue()) {
                if (armorPiece == material) {
                    return entry.getKey();
                }
            }
        }

        return null;
    }


}
