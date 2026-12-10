package pk.cola.excelentHcf.Classes.Bard;

import org.bukkit.Material;

public enum BardItem   {
    DamageFisicoBuff(Material.BLAZE_POWDER),
    ResistenceFisicoBuff(Material.IRON_INGOT),

    DamageProyectilBuff(Material.SPECTRAL_ARROW),
    ResistenceProyectilBuff(Material.PHANTOM_MEMBRANE);

    private final Material material;

    BardItem(Material material) {
        this.material = material;
    }

    public Material getMaterial() {
        return material;
    }
    public static BardItem fromMaterial(Material material) {
        for (BardItem item : values()) {
            if (item.material == material) {
                return item;
            }
        }

        return null;
    }
}
