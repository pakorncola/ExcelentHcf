package pk.cola.excelentHcf.Config;


import pk.cola.excelentHcf.Config.Classs.BardConfig;
import pk.cola.excelentHcf.Config.Classs.MageConfig;
import pk.cola.excelentHcf.Config.Faction.FactionConfig;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import pk.cola.excelentHcf.Config.Classs.ClassDefinition;

import java.util.Map;

public final class PluginConfig {

    private final FactionConfig faction;
    private final Map<String, ClassDefinition> classes;

    private final BardConfig bardConfig;
    private final MageConfig mageConfig;

    private final double radioBardEffect;
    private final double radioMagueEffect;
    private final double radioDiamondEffect;


    @JsonCreator
    public PluginConfig(
            @JsonProperty("faction") FactionConfig faction,
            @JsonProperty("classes") Map<String, ClassDefinition> classes,
            @JsonProperty("bard") BardConfig bardConfig,
            @JsonProperty("mage") MageConfig mageConfig,
            @JsonProperty("radio-bard-effect")double radioBardEffect,
            @JsonProperty("radio-mage-effect") double radioMagueEffect,
            @JsonProperty("radio-diamond-effect") double radioDiamondEffect
    ) {
        this.faction = faction;
        this.classes = classes == null
                ? Map.of()
                : Map.copyOf(classes);
        this.bardConfig = bardConfig;
        this.mageConfig = mageConfig;
        this.radioBardEffect = radioBardEffect;
        this.radioMagueEffect = radioMagueEffect;
        this.radioDiamondEffect = radioDiamondEffect;
    }

    public FactionConfig getFaction() {
        return faction;
    }

    public Map<String, ClassDefinition> getClasses() {
        return classes;
    }

    public ClassDefinition getClass(String id) {
        return classes.get(id);
    }

    public double getRadioBardEffect() {
        return radioBardEffect;
    }

    public double getRadioMageEffect() {
        return radioMagueEffect;
    }
    public double getRadioDiamondEffect() {
        return radioDiamondEffect;
    }

    public BardConfig getBardConfig() {
        return bardConfig;
    }

    public MageConfig getMageConfig() {
        return mageConfig;
    }


}

