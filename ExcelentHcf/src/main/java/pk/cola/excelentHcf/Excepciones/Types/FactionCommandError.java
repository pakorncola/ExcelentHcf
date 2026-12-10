package pk.cola.excelentHcf.Excepciones.Types;

import pk.cola.excelentHcf.Excepciones.Faction.FactionError;

public enum FactionCommandError implements FactionError {

    INVALID_COMMAND_CONTEXT(
            "El contexto del comando no es válido."
    ),

    PLAYER_ONLY(
            "Este comando solo puede ejecutarse por un jugador."
    ),

    CONSOLE_NOT_ALLOWED(
            "Este comando no puede ejecutarse desde la consola."
    );

    private final String message;

    FactionCommandError(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
