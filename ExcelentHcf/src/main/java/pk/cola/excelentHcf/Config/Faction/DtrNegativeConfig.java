package pk.cola.excelentHcf.Config.Faction;

import java.time.Duration;

public final class DtrNegativeConfig {

    private final int maximo;
    private final long tiempoBanMinutos;

    public DtrNegativeConfig(
            int maximo,
            long tiempoBanMinutos
    ) {
        this.maximo = maximo;
        this.tiempoBanMinutos = tiempoBanMinutos;
    }

    public int getMaximo() {
        return maximo;
    }

    public Duration getTiempoBan() {
        return Duration.ofMinutes(tiempoBanMinutos);
    }
}
