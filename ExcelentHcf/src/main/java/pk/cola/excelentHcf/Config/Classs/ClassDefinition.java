package pk.cola.excelentHcf.Config.Classs;

import java.util.Map;

public final class ClassDefinition {

    private final String displayName;
    private final Map<String, ClassAttributeDefinition> attributes;
    private final ClassCombatModifiers combat;

    public ClassDefinition(
            String displayName,
            Map<String, ClassAttributeDefinition> attributes,
            ClassCombatModifiers combat
    ) {
        this.displayName = displayName;
        this.attributes = Map.copyOf(attributes);
        this.combat = combat;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Map<String, ClassAttributeDefinition> getAttributes() {
        return attributes;
    }

    public ClassCombatModifiers getCombat() {
        return combat;
    }
}
