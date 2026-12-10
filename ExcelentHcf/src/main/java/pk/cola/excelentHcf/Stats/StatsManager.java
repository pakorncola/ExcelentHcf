package pk.cola.excelentHcf.Stats;

import dev.aurelium.auraskills.api.registry.NamespacedId;
import dev.aurelium.auraskills.api.stat.CustomStat;
import dev.aurelium.auraskills.api.trait.CustomTrait;

public class StatsManager {
    public static final CustomTrait Fuerza = CustomTrait
            .builder(NamespacedId.of("hcf", "fuerza"))
                    .displayName("Fuerza Fisica")
                    .build();
    public static final CustomTrait Presicion = CustomTrait
            .builder(NamespacedId.of("hcf", "presicion"))
            .displayName("Presicion Proyectil")
            .build();



    public static final CustomStat FISICAL_DAMAGE = CustomStat.builder( NamespacedId.of("hcf","fisical_damage"))
            .displayName("Daño Fisico")
            .trait(Fuerza,0)
            .description("Aumenta el daño a Melee")
            .color("<#FFA500>")
            .symbol("⚔")
            .build();
    public static final CustomStat FISICAL_RESISTANCE_PORCENTUAL = CustomStat.builder( NamespacedId.of("hcf","fisical_resistance_porcentual"))
            .displayName("Resistencia Fisica %")
            .description("Disminuye el Daño Fisico %")
            .trait(Fuerza,0)
            .color("<#0F4C9C>")
            .symbol("▣")
            .build();
    public static final CustomStat FISICAL_RESISTANCE_PLANO = CustomStat.builder( NamespacedId.of("hcf","fisical_resistance_plano"))
            .displayName("Resistencia Fisica /-/")
            .description("Disminuye el Daño Fisico Plano")
            .trait(Fuerza,0)
            .color("<#0F4C9C>")
            .symbol("▨")
            .build();

    public static final CustomStat PROYECTIL_DAMAGE = CustomStat.builder( NamespacedId.of("hcf","proyectil_damage"))
            .displayName("Daño Proyectil")
            .trait(Fuerza,0)
            .description("Aumenta el daño de Proyectiles")
            .color("<#FFA500>")
            .symbol("➹")
            .build();

    public static final CustomStat PROYECTIL_RESISTANCE_PORCENTUAL = CustomStat.builder( NamespacedId.of("hcf","proyectil_resistance_porcentual"))
            .displayName("Resistencia Proyectil %")
            .description("Disminuye el Daño Proyectil Porcentual")
            .trait(Presicion,0)
            .color("<#008B45>")
            .symbol("◈")
            .build();
    public static final CustomStat PROYECTIL_RESISTANCE_PLANO = CustomStat.builder( NamespacedId.of("hcf","proyectil_resistance_plano"))
            .displayName("Resistencia Proyectil /-/")
            .description("Disminuye el Daño Proyectil Plano")
            .trait(Presicion,0)
            .color("<#008B45>")
            .symbol("◆")
            .build();

}
