package pk.cola.excelentHcf.Player;

import github.scarsz.discordsrv.dependencies.jackson.annotation.JsonCreator;
import github.scarsz.discordsrv.dependencies.jackson.annotation.JsonProperty;

import java.util.UUID;

    public final class PlayerClassData {

        private final UUID uuid;
        private String classId;
        private boolean armorSetEquipped;
        private boolean classValid;


    @JsonCreator
    public PlayerClassData(
            @JsonProperty("uuid") UUID uuid,
            @JsonProperty("class-id") String classId,
            @JsonProperty("armor-set-equipped") boolean armorSetEquipped,
            @JsonProperty("class-valid") boolean classValid
    ) {
        this.uuid = uuid;
        this.classId = classId;
        this.armorSetEquipped = armorSetEquipped;
        this.classValid = classValid;
    }

    public static PlayerClassData create(UUID uuid) {
        return new PlayerClassData(uuid, null, false,false);
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getClassId() {
        return classId;
    }
    public boolean getClassValid(){return classValid;}
    public void setClassValid(boolean setValidClass){this.classValid = setValidClass;}

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public boolean isArmorSetEquipped() {
        return armorSetEquipped;
    }

    public void setArmorSetEquipped(boolean armorSetEquipped) {
        this.armorSetEquipped = armorSetEquipped;
    }
}