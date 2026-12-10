package pk.cola.excelentHcf.Config.Faction;

public final class FactionDtrConfig {

    private final int inicial;
    private final int porMiembro;
    private final int perdidaPorMuerte;

    private final DtrRegenerationConfig regeneracion;
    private final DtrNegativeConfig negativo;

    public FactionDtrConfig(
            int inicial,
            int porMiembro,
            int perdidaPorMuerte,
            DtrRegenerationConfig regeneracion,
            DtrNegativeConfig negativo
    ) {
        this.inicial = inicial;
        this.porMiembro = porMiembro;
        this.perdidaPorMuerte = perdidaPorMuerte;
        this.regeneracion = regeneracion;
        this.negativo = negativo;
    }

    public int getInicial() {
        return inicial;
    }

    public int getPorMiembro() {
        return porMiembro;
    }

    public int getPerdidaPorMuerte() {
        return perdidaPorMuerte;
    }

    public DtrRegenerationConfig getRegeneracion() {
        return regeneracion;
    }

    public DtrNegativeConfig getNegativo() {
        return negativo;
    }
}
