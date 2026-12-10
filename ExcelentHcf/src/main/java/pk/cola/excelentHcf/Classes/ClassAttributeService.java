package pk.cola.excelentHcf.Classes;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pk.cola.excelentHcf.Config.Classs.AttributeOperation;
import pk.cola.excelentHcf.Config.Classs.ClassAttributeDefinition;
import pk.cola.excelentHcf.Config.Classs.ClassDefinition;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ClassAttributeService {

    private final JavaPlugin plugin;
    private final Map<String, ClassDefinition> definitions;
    private final Set<NamespacedKey> managedKeys = new HashSet<>();

    public ClassAttributeService(JavaPlugin plugin, Map<String, ClassDefinition> definitions) {
        this.plugin = plugin;
        this.definitions = definitions;
    }

    public void apply(Player player, String classId) {
        removeManagedModifiers(player);

        ClassDefinition definition = definitions.get(classId);
        if (definition == null) {
            return;
        }

        for (Map.Entry<String, ClassAttributeDefinition> entry
                : definition.getAttributes().entrySet()) {

            Attribute attribute = resolveAttribute(entry.getKey());
            if (attribute == null) {
                plugin.getLogger().warning(
                        "Atributo desconocido en la clase '" + classId
                                + "': " + entry.getKey()
                );
                continue;
            }

            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }

            ClassAttributeDefinition attributeDefinition = entry.getValue();
            NamespacedKey key = new NamespacedKey(
                    plugin,
                    "class_" + safeKey(classId) + "_"
                            + safeKey(entry.getKey())
            );

            AttributeModifier modifier = new AttributeModifier(
                    key,
                    attributeDefinition.getValue(),
                    mapOperation(attributeDefinition.getOperation())
            );

            // Evita duplicados si el jugador ya tenía este modificador.
            instance.removeModifier(key);
            instance.addModifier(modifier);
            managedKeys.add(key);
        }
    }

    public void removeManagedModifiers(Player player) {
        for (NamespacedKey key : managedKeys) {
            for (Attribute attribute : Registry.ATTRIBUTE) {
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance != null) {
                    instance.removeModifier(key);
                }
            }
        }
    }

    private Attribute resolveAttribute(String input) {
        NamespacedKey key = NamespacedKey.fromString(
                input.toLowerCase(Locale.ROOT)
        );

        return key == null ? null : Registry.ATTRIBUTE.get(key);
    }

    private AttributeModifier.Operation mapOperation(
            AttributeOperation operation
    ) {
        return switch (operation) {
            case ADD_NUMBER -> AttributeModifier.Operation.ADD_NUMBER;
            case ADD_SCALAR -> AttributeModifier.Operation.ADD_SCALAR;
            case MULTIPLY_SCALAR_1 ->
                    AttributeModifier.Operation.MULTIPLY_SCALAR_1;
        };
    }

    private String safeKey(String input) {
        return input.toLowerCase(Locale.ROOT)
                .replace(':', '_')
                .replaceAll("[^a-z0-9._/-]", "_");
    }
}
