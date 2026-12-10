package pk.cola.excelentHcf.Config.Classs;


import java.util.Locale;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public final class ClassConfig {

    private final Map<String, ClassDefinition> classes;


    @JsonCreator
    public ClassConfig(
            @JsonProperty("classes")
            Map<String, ClassDefinition> classes
    ) {
        this.classes = classes == null
                ? Map.of()
                : Map.copyOf(classes);
    }

    @JsonProperty("classes")
    public Map<String, ClassDefinition> getClasses() {
        return classes;
    }

    public ClassDefinition get(String id) {
        return classes.get(id);
    }

    public boolean contains(String id) {
        return classes.containsKey(id);
    }
}
