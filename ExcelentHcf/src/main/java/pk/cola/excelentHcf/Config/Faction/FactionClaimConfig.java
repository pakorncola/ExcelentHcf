package pk.cola.excelentHcf.Config.Faction;

public class FactionClaimConfig {
    private final int maxClaimBlocksArea;
    private final int minClaimBlocksArea;
    private final int separationClaimsBlocks;
    private final SideConfig side;


    public FactionClaimConfig(int minClaimBlocksArea, int maxClaimBlocksArea, int separationClaimsBlocks, int minSide1, int maxSide1, int minSide2, int maxSide2, SideConfig side) {
        this.minClaimBlocksArea = minClaimBlocksArea;
        this.maxClaimBlocksArea = maxClaimBlocksArea;
        this.separationClaimsBlocks = separationClaimsBlocks;
        this.side = side;
    }

    public int getMaxClaimBlocksArea() {
        return maxClaimBlocksArea;
    }

    public int getMinClaimBlocksArea() {
        return minClaimBlocksArea;
    }

    public int getSeparationClaimsBlocks() {
        return separationClaimsBlocks;
    }

    public SideConfig getSide() {
        return side;
    }
}
