package pk.cola.excelentHcf.Excepciones.Types;

import pk.cola.excelentHcf.Excepciones.Faction.FactionError;

public enum FactionPermissionError implements FactionError {

    NO_PERMISSION("No tienes permiso para ejecutar este comando."),
    INSUFFICIENT_RANK("No tienes el rango necesario dentro de la faction."),
    LOWER_RANK("Tu rango es menor al Jugador Indicado");

    private final String message;

    FactionPermissionError(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
