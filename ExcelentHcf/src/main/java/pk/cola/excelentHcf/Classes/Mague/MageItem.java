package pk.cola.excelentHcf.Classes.Mague;

import org.bukkit.Material;

public enum MageItem {
    DamageFisicoDebuff(Material.COAL),
    VulnerabilityDebuff(Material.SPIDER_EYE),

    DamageProyectilDebuff(Material.CHARCOAL),
    VulnerabilityProyectilDDebuff(Material.FERMENTED_SPIDER_EYE);

    private final Material material;

    MageItem(Material material) {
        this.material = material;
    }

    public Material getMaterial() {
        return material;
    }

    public static MageItem fromMaterial(Material material) {
        for (MageItem item : values()) {
            if (item.material == material) {
                return item;
            }
        }

        return null;
    }
}