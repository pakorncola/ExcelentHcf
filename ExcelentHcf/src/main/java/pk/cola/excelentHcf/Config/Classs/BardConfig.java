package pk.cola.excelentHcf.Config.Classs;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;


public class BardConfig {
    private final double damageFisicoBuff;
    private final double resistanceFisicoBuff;
    private final double damageProyectilBuff;
    private final double resistanceProyectilBuff;

    @JsonCreator
    public BardConfig(
            @JsonProperty("damage-fisico-buff") double damageFisicoBuff,
            @JsonProperty("resistance-fisico-buff")double resistanceFisicoBuff,
            @JsonProperty("damage-proyectil-buff")double damageProyectilBuff,
            @JsonProperty("resistance-proyectil-buff")double resistanceProyectilBuff
    ){

        this.damageFisicoBuff = damageFisicoBuff;
        this.resistanceFisicoBuff = resistanceFisicoBuff;
        this.damageProyectilBuff = damageProyectilBuff;
        this.resistanceProyectilBuff = resistanceProyectilBuff;
    }

    public double getDamageFisicoBuff() {
        return damageFisicoBuff;
    }

    public double getResistanceFisicoBuff() {
        return resistanceFisicoBuff;
    }

    public double getDamageProyectilBuff() {
        return damageProyectilBuff;
    }

    public double getResistanceProyectilBuff() {
        return resistanceProyectilBuff;
    }
}
