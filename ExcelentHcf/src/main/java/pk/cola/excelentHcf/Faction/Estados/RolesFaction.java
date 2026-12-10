package pk.cola.excelentHcf.Faction.Estados;

import java.util.Optional;

public enum RolesFaction {
    LEADER(3),
    CO_LEADER(2),
    CAPTAIN(1),
    MEMBER(0);

    public final int peso;

    RolesFaction(int peso) {
        this.peso = peso;
    }
    public RolesFaction promote() {
        for (RolesFaction rol : values()) {
            if (rol.peso == this.peso + 1) {
                return rol;
            }
        }
        return null;
    }
    public RolesFaction demote(){
        for (RolesFaction rol : values()) {
            if (rol.peso == this.peso - 1) {
                return rol;
            }
        }
        return null;
    }
}
