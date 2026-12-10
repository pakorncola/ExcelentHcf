package pk.cola.excelentHcf;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;

public class ExcelentHcfBootstrap implements PluginBootstrap {

    public static final Key FISICAL_DAMAGE_KEY =
            Key.key("excelenthcf", "fisical_damage");
    public static final Key FISICAL_DEFENSE_PLANO =
            Key.key("excelenthcf", "fisical_defense_plano");
    public static final Key FISICAL_DEFENSE_PORCENTUAL =
            Key.key("excelenthcf", "fisical_defense_porcentual");

    public static final Key PROYECTIL_DAMAGE_KEY =
            Key.key("excelenthcf", "proyectil_damage");
    public static final Key PROYECTIL_DEFENSE_PLANO =
            Key.key("excelenthcf", "proyectil_defense_plano");
    public static final Key PROYECTIL_DEFENSE_PORCENTUAL =
            Key.key("excelenthcf", "proyectil_defense_porcentual");

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(FISICAL_DAMAGE_KEY),
                            builder -> builder
                                    .description(Component.text("Daño físico"))
                                    .supportedItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_MELEE_WEAPON
                                            )
                                    )
                                    .primaryItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_MELEE_WEAPON
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.HAND)
                    );
                }
        );
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(FISICAL_DEFENSE_PLANO),
                            builder -> builder
                                    .description(Component.text("Defensa Fisica Plana"))
                                    .supportedItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .primaryItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.ARMOR)
                    );
                }
        );
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(FISICAL_DEFENSE_PORCENTUAL),
                            builder -> builder
                                    .description(Component.text("Defensa Fisica Porcentual"))
                                    .supportedItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .primaryItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.ARMOR)
                    );
                }
        );

        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(PROYECTIL_DAMAGE_KEY),
                            builder -> builder
                                    .description(Component.text("Daño Proyectil"))
                                    .supportedItems(
                                            RegistrySet.keySet(
                                                    RegistryKey.ITEM,
                                                    ItemTypeKeys.BOW,
                                                    ItemTypeKeys.CROSSBOW
                                            )
                                    )
                                    .primaryItems(
                                            RegistrySet.keySet(
                                                    RegistryKey.ITEM,
                                                    ItemTypeKeys.BOW,
                                                    ItemTypeKeys.CROSSBOW
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.OFFHAND,EquipmentSlotGroup.HAND)
                    );
                }
        );
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(PROYECTIL_DEFENSE_PLANO),
                            builder -> builder
                                    .description(Component.text("Defensa Proyectil Plana"))
                                    .supportedItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .primaryItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.ARMOR)
                    );
                }
        );
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose(), event -> {

                    event.registry().register(
                            EnchantmentKeys.create(PROYECTIL_DEFENSE_PORCENTUAL),
                            builder -> builder
                                    .description(Component.text("Defensa Proyectil Porcentual"))
                                    .supportedItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .primaryItems(
                                            event.getOrCreateTag(
                                                    ItemTypeTagKeys.ENCHANTABLE_ARMOR
                                            )
                                    )
                                    .weight(10)
                                    .maxLevel(3)
                                    .minimumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(1, 10)
                                    )
                                    .maximumCost(
                                            EnchantmentRegistryEntry.EnchantmentCost.of(20, 10)
                                    )
                                    .anvilCost(2)
                                    .activeSlots(EquipmentSlotGroup.ARMOR)
                    );
                }
        );

    }
}
