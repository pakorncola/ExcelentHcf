package pk.cola.excelentHcf.Claims;

import com.sk89q.worldedit.math.BlockVector3;
import org.bukkit.World;
import pk.cola.excelentHcf.Faction.F.Faction;

public class Claim {
    private final Faction faction;
    private final World world;
    private boolean hasPos1;
    private boolean hasPos2;

    private int minX;
    private int maxX;
    private int minZ;
    private int maxZ;

    public Claim(Faction faction, World world){
        this.faction = faction;
        this.world = world;
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxZ() {
        return maxZ;
    }

    public int getMinZ() {
        return minZ;
    }

    public int getMaxX() {
        return maxX;
    }

    public boolean hasPos1() {
        return hasPos1;
    }

    public boolean hasPos2() {
        return hasPos2;
    }
    public boolean hasBothPos(){
        return hasPos1 && hasPos2;
    }
    public void setPos1(int x, int z) {
        this.minX = x;
        this.minZ = z;
        this.hasPos1 = true;
    }
    public void setPos2(int x, int z) {
        this.maxX = x;
        this.maxZ = z;
        this.hasPos2 = true;
    }


    public void setMaxX(int maxX) {
        this.maxX = maxX;
    }

    public void setMaxZ(int maxZ) {
        this.maxZ = maxZ;
    }

    public void setMinX(int minX) {
        this.minX = minX;
    }

    public void setMinZ(int minZ) {
        this.minZ = minZ;
    }
    public BlockVector3 getMinimumPoint() {
        return BlockVector3.at(
                Math.min(minX, maxX),
                world.getMinHeight(),
                Math.min(minZ, maxZ)
        );
    }

    public BlockVector3 getMaximumPoint() {
        return BlockVector3.at(
                Math.max(minX, maxX),
                world.getMaxHeight(),
                Math.max(minZ, maxZ)
        );
    }


    public Faction getFaction() {
        return faction;
    }
}
