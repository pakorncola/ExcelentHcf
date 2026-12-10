package pk.cola.excelentHcf.Config.Faction;

public class SideConfig {
    private final int minSide1;
    private final int maxSide1;
    private final int minSide2;
    private final int maxSide2;

    public SideConfig(int minSide1, int maxSide1, int minSide2, int maxSide2) {
        this.minSide1 = minSide1;
        this.maxSide1 = maxSide1;
        this.minSide2 = minSide2;
        this.maxSide2 = maxSide2;
    }

    public int getMaxSide1() {
        return maxSide1;
    }

    public int getMaxSide2() {
        return maxSide2;
    }

    public int getMinSide1() {
        return minSide1;
    }

    public int getMinSide2() {
        return minSide2;
    }
}
