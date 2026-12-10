package pk.cola.excelentHcf.Config.Faction;

import java.time.Duration;

public final class DtrRegenerationConfig {

    private final long tiempoInicialMinutos;
    private final long intervaloMinutos;
    private final int cantidad;

    public DtrRegenerationConfig(
            long tiempoInicialMinutos,
            long intervaloMinutos,
            int cantidad
    ) {
        this.tiempoInicialMinutos = tiempoInicialMinutos;
        this.intervaloMinutos = intervaloMinutos;
        this.cantidad = cantidad;
    }

    public Duration getTiempoInicial() {
        return Duration.ofMinutes(tiempoInicialMinutos);
    }

    public Duration getIntervalo() {
        return Duration.ofMinutes(intervaloMinutos);
    }

    public int getCantidad() {
        return cantidad;
    }
}
