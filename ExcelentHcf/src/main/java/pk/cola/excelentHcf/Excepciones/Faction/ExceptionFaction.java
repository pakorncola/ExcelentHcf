package pk.cola.excelentHcf.Excepciones.Faction;

public class ExceptionFaction extends RuntimeException {

    private final FactionError error;

    public ExceptionFaction(
            FactionError error
    ) {
        super(error.getMessage());
        this.error = error;
    }

    public ExceptionFaction(
            FactionError error,
            Throwable cause
    ) {
        super(error.getMessage(), cause);
        this.error = error;
    }

    public ExceptionFaction(
            FactionError error,
            String message
    ) {
        super(message);
        this.error = error;
    }

    public FactionError getError() {
        return error;
    }
}
