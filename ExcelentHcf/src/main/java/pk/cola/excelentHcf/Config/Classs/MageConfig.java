package pk.cola.excelentHcf.Config.Classs;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class MageConfig {
    private final double damageFisicoDebuff;
    private final double vulnerabilityFisicoDebuff;
    private final double damageProyectilDebuff;
    private final double vulnerabilityProyectilDebuff;
    @JsonCreator
    public MageConfig(
            @JsonProperty("damage-fisico-debuff")double damageFisicoDebuff,
            @JsonProperty("vulnerability-fisico-debuff")double vulnerabilityFisicoDebuff,
            @JsonProperty("damage-proyectil-debuff")double damageProyectilDebuff,
            @JsonProperty("vulnerability-proyectil-debuff")double vulnerabilityProyectilDebuff
    ) {
        this.damageFisicoDebuff = damageFisicoDebuff;
        this.vulnerabilityFisicoDebuff = vulnerabilityFisicoDebuff;
        this.damageProyectilDebuff = damageProyectilDebuff;
        this.vulnerabilityProyectilDebuff = vulnerabilityProyectilDebuff;
    }

    public double getDamageFisicoDebuff() {
        return damageFisicoDebuff;
    }

    public double getVulnerabilityFisicoDebuff() {
        return vulnerabilityFisicoDebuff;
    }

    public double getDamageProyectilDebuff() {
        return damageProyectilDebuff;
    }

    public double getVulnerabilityProyectilDebuff() {
        return vulnerabilityProyectilDebuff;
    }
}
