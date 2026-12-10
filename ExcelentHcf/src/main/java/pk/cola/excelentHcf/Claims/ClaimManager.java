package pk.cola.excelentHcf.Claims;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClaimManager {
    private static final Map<Faction, Claim> claims = new ConcurrentHashMap<>();
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();

    public static Claim getClaim(Faction faction){
        return  claims.get(faction);
    }
    public static void savePos(Faction faction, Block block, PositionClaim pos){
        Claim claim = claims.get(faction);

        if (claim != null){
            switch (pos){
                case POS1 -> {
                    claim.setPos1(block.getX(), block.getZ());

                }
                case POS2 -> {
                    claim.setPos2(block.getX(), block.getZ());
                }
            }
            claims.put(faction,claim);
            return;
        }

        claim = new Claim(faction, Bukkit.getWorld(config.getFaction().getWorldClaims()));
        switch (pos){
            case POS1 -> {
                claim.setPos1(block.getX(), block.getZ());

            }
            case POS2 -> {
                claim.setPos2(block.getX(), block.getZ());
            }
        }
        claims.put(faction,claim);

    }
    public static boolean hasPosition(Faction faction, PositionClaim pos) {
        Claim claim = claims.get(faction);

        if (claim == null) {
            return false;
        }

        return switch (pos) {
            case POS1 -> claim.hasPos1();
            case POS2 -> claim.hasPos2();
        };
    }

    public static boolean validNewPositionSides(
            Faction faction,
            PositionClaim pos,
            Location location
    ) {
        ClaimDimensions dimensions = getClaimDimensions(faction, pos, location);

        if (dimensions == null) {
            return false;
        }

        var claimConfig = config.getFaction().getClaim();
        var sideConfig = claimConfig.getSide();

        return dimensions.side1() >= sideConfig.getMinSide1()
                && dimensions.side1() <= sideConfig.getMaxSide1()
                && dimensions.side2() >= sideConfig.getMinSide2()
                && dimensions.side2() <= sideConfig.getMaxSide2();
    }

    public static boolean validNewPositionArea(
            Faction faction,
            PositionClaim pos,
            Location location
    ) {
        ClaimDimensions dimensions = getClaimDimensions(faction, pos, location);

        if (dimensions == null) {
            return false;
        }

        var claimConfig = config.getFaction().getClaim();

        return dimensions.area() >= claimConfig.getMinClaimBlocksArea()
                && dimensions.area() <= claimConfig.getMaxClaimBlocksArea();
    }
    private static ClaimDimensions getClaimDimensions(
            Faction faction,
            PositionClaim pos,
            Location location
    ) {
        if (faction == null || pos == null
                || location == null || location.getWorld() == null) {
            return null;
        }

        Claim claim = claims.get(faction);

        if (claim == null) {
            return null;
        }

        int otherX;
        int otherZ;

        if (pos == PositionClaim.POS1) {
            if (!claim.hasPos2()) {
                return null;
            }

            otherX = claim.getMaxX();
            otherZ = claim.getMaxZ();
        } else {
            if (!claim.hasPos1()) {
                return null;
            }

            otherX = claim.getMinX();
            otherZ = claim.getMinZ();
        }

        int newX = location.getBlockX();
        int newZ = location.getBlockZ();

        int side1 = Math.abs(newX - otherX) + 1;
        int side2 = Math.abs(newZ - otherZ) + 1;

        long area = (long) side1 * side2;

        return new ClaimDimensions(side1, side2, area);
    }
    public static boolean hasBothPositions(Faction faction) {
        Claim claim = claims.get(faction);

        return claim != null
                && claim.hasPos1()
                && claim.hasPos2();
    }

    public static boolean validClaimSides(Faction faction) {
        ClaimDimensions dimensions = getClaimDimensions(faction);

        if (dimensions == null) {
            return false;
        }

        var claimConfig = config.getFaction().getClaim();
        var sideConfig = claimConfig.getSide();

        return dimensions.side1() >= sideConfig.getMinSide1()
                && dimensions.side1() <= sideConfig.getMaxSide1()
                && dimensions.side2() >= sideConfig.getMinSide2()
                && dimensions.side2() <= sideConfig.getMaxSide2();
    }

    public static boolean validClaimArea(Faction faction) {
        ClaimDimensions dimensions = getClaimDimensions(faction);

        if (dimensions == null) {
            return false;
        }

        var claimConfig = config.getFaction().getClaim();

        return dimensions.area() >= claimConfig.getMinClaimBlocksArea()
                && dimensions.area() <= claimConfig.getMaxClaimBlocksArea();
    }

    private static ClaimDimensions getClaimDimensions(Faction faction) {
        if (faction == null) {
            return null;
        }

        Claim claim = claims.get(faction);

        if (claim == null || !claim.hasPos1() || !claim.hasPos2()) {
            return null;
        }

        int side1 = Math.abs(claim.getMaxX() - claim.getMinX()) + 1;
        int side2 = Math.abs(claim.getMaxZ() - claim.getMinZ()) + 1;

        long area = (long) side1 * side2;

        return new ClaimDimensions(side1, side2, area);
    }


    private record ClaimDimensions(int side1, int side2, long area) {}
    public static void removeClaim(Faction faction){
        claims.remove(faction);
    }
}
