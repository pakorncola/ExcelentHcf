package pk.cola.excelentHcf.Faction.F;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.bukkit.OfflinePlayer;


import java.util.UUID;


public class Faction {
    private final UUID id;
    private String nombreGUI;
    private final String nombreMemory;
    private int puntos = 0;
    private int moneyFaction;

    public Faction(String nombreGUI, OfflinePlayer owner) {
        this.nombreMemory = nombreGUI.toLowerCase();
        this.id = UUID.randomUUID();
        this.nombreGUI = nombreGUI;


        this.puntos = 0;
    }
    @JsonCreator
    public Faction(
            @JsonProperty("FactionId") UUID id,
            @JsonProperty("nombreGUI") String nombreGUI,
            @JsonProperty("nombreMemory") String nombreMemory,
            @JsonProperty("puntos") int puntos,
            @JsonProperty("moneyFaction") int moneyFaction
    ) {
        this.id = id;
        this.nombreGUI = nombreGUI;
        this.nombreMemory = nombreMemory;
        this.puntos = puntos;
        this.moneyFaction = moneyFaction;
    }


    public String getNombreGUI() {
        return nombreGUI;
    }
    public String getNombreMemory(){
        return nombreMemory;
    }

    public int getMoneyFaction() {
        return moneyFaction;
    }

    public int getPuntos() {
        return puntos;
    }

    public UUID getId() {
        return id;
    }

    public void setMoneyFaction(int money) {
        this.moneyFaction = money;
    }
    public void addMoneyFaction(int money) {
        this.moneyFaction += money;
    }
    public void removeMoneyFaction(int money) {
        this.moneyFaction -= money;
    }

}
