package pk.cola.excelentHcf.Claims;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.domains.DefaultDomain;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.RegionGroup;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.FactionEvents.FactionActionContext;
import pk.cola.excelentHcf.FactionEvents.FactionEvents;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;

import java.util.*;

public class ManagerRegion {
    private static final String REGION_PREFIX = "faction-";
    private final RegionManager regionManager;
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();

    private final RegionContainer regionContainer;

    public ManagerRegion(World world) {
        this.regionContainer = WorldGuard.getInstance().getPlatform().getRegionContainer();
        regionManager = regionContainer.get(BukkitAdapter.adapt(world));

        if (regionManager == null) {
            throw new IllegalStateException(
                    "No se pudo obtener el RegionManager del mundo "
                            + world.getName()
            );
        }
    }

    private String getRegionId(Faction faction) {
        return REGION_PREFIX + faction.getId();
    }

    public ProtectedRegion createRegion(Faction faction, BlockVector3 minimum, BlockVector3 maximum) {
        String regionId = getRegionId(faction);
        ProtectedCuboidRegion region = new ProtectedCuboidRegion(regionId, minimum, maximum);

        syncMembers(region, faction);
        applyDefaultHcfFlags(region);

        regionManager.addRegion(region);


        return region;

    }
    public boolean removeRegion(Faction faction) {
        String regionId = getRegionId(faction);

        if (!regionManager.hasRegion(regionId)) {
            return false;
        }

        regionManager.removeRegion(regionId);

        return true;
    }
    public boolean hasRegionWithinSeparation(Claim claim, int separation) {
        if (claim == null) {
            throw new IllegalArgumentException("El claim no puede ser null");
        }

        if (separation < 0) {
            throw new IllegalArgumentException(
                    "La separación no puede ser negativa"
            );
        }

        // Normalizar las coordenadas del claim propuesto.
        int minX = Math.min(claim.getMinX(), claim.getMaxX());
        int maxX = Math.max(claim.getMinX(), claim.getMaxX());
        int minZ = Math.min(claim.getMinZ(), claim.getMaxZ());
        int maxZ = Math.max(claim.getMinZ(), claim.getMaxZ());

        // Ampliar el rectángulo para comprobar la separación.
        int expandedMinX = minX - separation;
        int expandedMaxX = maxX + separation;
        int expandedMinZ = minZ - separation;
        int expandedMaxZ = maxZ + separation;

        for (ProtectedRegion region : regionManager.getRegions().values()) {
            String regionId = region.getId();

            // Solo interesan los claims de facciones.
            if (!regionId.toLowerCase(Locale.ROOT)
                    .startsWith(REGION_PREFIX)) {
                continue;
            }

            BlockVector3 regionMin = region.getMinimumPoint();
            BlockVector3 regionMax = region.getMaximumPoint();

            // Comprobar intersección horizontal entre los rectángulos.
            boolean overlapsX =
                    expandedMinX <= regionMax.x()
                            && expandedMaxX >= regionMin.x();

            boolean overlapsZ =
                    expandedMinZ <= regionMax.z()
                            && expandedMaxZ >= regionMin.z();

            if (overlapsX && overlapsZ) {
                return true;
            }
        }

        return false;
    }
    public ProtectedRegion modifyRegion(Faction faction, BlockVector3 minimum, BlockVector3 maximum) {

        String regionId = getRegionId(faction);
        ProtectedRegion oldRegion = regionManager.getRegion(regionId);


        ProtectedCuboidRegion newRegion =
                new ProtectedCuboidRegion(
                        regionId,
                        minimum,
                        maximum
                );


        copyRegionData(oldRegion, newRegion);

        regionManager.addRegion(newRegion);

        return newRegion;
    }

    public Optional<ProtectedRegion> getRegion(Faction faction) {
        return Optional.ofNullable(
                regionManager.getRegion(
                        getRegionId(faction)
                )
        );
    }
    public boolean exists(Faction faction) {
        return regionManager.hasRegion(
                getRegionId(faction)
        );
    }

    public void addMember(Faction faction, UUID playerId) {
        Optional<ProtectedRegion> region = getRegion(faction);
        if (region.isEmpty()) return;

        region.get().getMembers().addPlayer(playerId);
    }
    public void removeMember(Faction faction ,UUID playerId) {
        Optional<ProtectedRegion> region = getRegion(faction);
        if (region.isEmpty()) return;

        region.get().getMembers().removePlayer(playerId);
    }
    public void addOwner(Faction faction, UUID playerId) {
        ProtectedRegion region = getRegion(faction).get();

        region.getOwners().addPlayer(playerId);
    }
    public void removeOwner(Faction faction, UUID playerId) {
        ProtectedRegion region = getRegion(faction).get();

        region.getOwners().removePlayer(playerId);
    }
    public <V, F extends Flag<V>> void setFlag(Faction faction, F flag, V value) {

        ProtectedRegion region = getRegion(faction).get();

        region.setFlag(flag, value);
    }
    public <V, F extends Flag<V>> V getFlag(Faction faction, F flag) {

        ProtectedRegion region = getRegion(faction).get();

        return region.getFlag(flag);
    }
    public void setStateFlag(Faction faction, StateFlag flag, StateFlag.State state) {
        setFlag(faction, flag, state);
    }
    public boolean isLocationRegion(Location location) {
        int separation = config.getFaction().getClaim().getSeparationClaimsBlocks();

        int x = location.getBlockX();
        int z = location.getBlockZ();

        for (ProtectedRegion region: regionManager.getRegions().values()) {
            if (region.contains(x, location.getBlockY(), z)) {
                return true;
            }
            if (region.getId().equalsIgnoreCase("__global__")) {
                continue;
            }

            int minX = region.getMinimumPoint().x() - separation;
            int maxX = region.getMaximumPoint().x() + separation;
            int minZ = region.getMinimumPoint().z() - separation;
            int maxZ = region.getMaximumPoint().z() + separation;

            if (x >= minX && x <= maxX
                    && z >= minZ && z <= maxZ) {
                return true;
            }
        }

        return false;
    }

    private void syncMembers(ProtectedRegion region, Faction faction) {

        DefaultDomain members = region.getMembers();

        /*
         * Limpiar miembros actuales de WorldGuard.
         */
        members.getUniqueIds().forEach(members::removePlayer);

        /*
         * Añadir miembros actuales de la faction.
         */
        for (FactionMember member : FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId())) {

            members.addPlayer(
                    member.getPlayerID()
            );
        }
    }
    public boolean isLocationRegion(Location location, Faction faction) {

        String regionId = getRegionId(faction);
        ProtectedRegion region = regionManager.getRegion(regionId);

        if (region == null) {
            return false;
        }

        return region.contains(
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }
    public boolean isRegionHome(Faction faction){
        ProtectedRegion region = regionManager.getRegion(getRegionId(faction));
        com.sk89q.worldedit.util.Location WorldEditLocation = region.getFlag(Flags.TELE_LOC);
        return WorldEditLocation != null;
    }
    public Location getRegionHome(Faction faction   ){
        ProtectedRegion region = regionManager.getRegion(
                getRegionId(faction)
        );
        com.sk89q.worldedit.util.Location worldEditLocation =
                region.getFlag(Flags.TELE_LOC);

        if (worldEditLocation == null) {
            return null;
        }

        return BukkitAdapter.adapt(worldEditLocation);

    }
    public boolean setRegionHome(Faction faction, Location location ,Player player) {

        ProtectedRegion region = regionManager.getRegion(getRegionId(faction));

        if (region == null) {
            return false;
        }
        com.sk89q.worldedit.util.Location oldWorldEditLocation =
                region.getFlag(Flags.TELE_LOC);

        Location oldLocation = oldWorldEditLocation != null
                ? BukkitAdapter.adapt(oldWorldEditLocation)
                : null;
        region.setFlag(Flags.TELE_LOC, BukkitAdapter.adapt(location));

        try {
            regionManager.save();
        } catch (Exception exception) {

            exception.printStackTrace();
            return false;
        }



        FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.SETHOME,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        serializeLocation(oldLocation)+"/"+serializeLocation(location),

                        Map.of()
                )
        );

        return true;
    }
    public String serializeLocation(Location location) {
        if (location == null) {
            return "NONE";
        }

        return String.format(
                Locale.ROOT,
                "%.2f,%.2f,%.2f,%.2f,%.2f",
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getPitch(),
                location.getYaw()
        );
    }
    public boolean enableRaid(Faction faction) {
        if (faction == null) {
            return false;
        }
        if (regionManager == null) {
            return false;
        }

        ProtectedRegion region = regionManager.getRegion(getRegionId(faction));

        if (region == null) {
            return false;
        }

        // Restaurar las flags que se modificaron para Raid.
        region.setFlag(Flags.BUILD, StateFlag.State.ALLOW);


        region.setFlag(Flags.MYCELIUM_SPREAD, StateFlag.State.ALLOW);
        region.setFlag(Flags.MUSHROOMS, StateFlag.State.ALLOW);

        try {
            regionManager.save();
        } catch (Exception exception) {

            return false;
        }

        return true;
    }
    public boolean disableRaid(Faction faction) {
        if (faction == null) {
            return false;
        }

        if (regionManager == null) {
            return false;
        }

        ProtectedRegion region = regionManager.getRegion(getRegionId(faction));
        if (region == null) {
            return false;
        }
        region.setFlag(Flags.BUILD, StateFlag.State.DENY);

        region.setFlag(Flags.MYCELIUM_SPREAD, StateFlag.State.DENY);
        region.setFlag(Flags.MUSHROOMS, StateFlag.State.DENY);


        try {
            regionManager.save();
        } catch (Exception exception) {
            return false;
        }

        return true;
    }
    private void applyDefaultHcfFlags(ProtectedRegion region) {
        region.setFlag(Flags.DENY_MESSAGE,"");


        // Explosiones / daño del entorno
        region.setFlag(Flags.OTHER_EXPLOSION, StateFlag.State.DENY);
        region.setFlag(Flags.CREEPER_EXPLOSION, StateFlag.State.DENY);
        region.setFlag(Flags.TNT, StateFlag.State.DENY);
        region.setFlag(Flags.GHAST_FIREBALL, StateFlag.State.DENY);
        region.setFlag(Flags.ENDERDRAGON_BLOCK_DAMAGE, StateFlag.State.DENY);
        region.setFlag(Flags.RAVAGER_RAVAGE, StateFlag.State.DENY);
        region.setFlag(Flags.BREEZE_WIND_CHARGE, StateFlag.State.DENY);

        // Fuego / líquidos
        region.setFlag(Flags.FIRE_SPREAD, StateFlag.State.DENY);
        region.setFlag(Flags.LAVA_FIRE, StateFlag.State.DENY);
        region.setFlag(Flags.LAVA_FLOW, StateFlag.State.DENY);
        region.setFlag(Flags.WATER_FLOW, StateFlag.State.DENY);
        region.setFlag(Flags.LIGHTER, StateFlag.State.ALLOW);

        // Bloques
        region.setFlag(Flags.BLOCK_BREAK, StateFlag.State.DENY);
        region.setFlag(Flags.BLOCK_PLACE, StateFlag.State.DENY);
        region.setFlag(Flags.TRAMPLE_BLOCKS, StateFlag.State.DENY);
        region.setFlag(Flags.PISTONS, StateFlag.State.DENY);

        // Interacción
        region.setFlag(Flags.INTERACT, StateFlag.State.DENY);
        region.setFlag(Flags.USE, StateFlag.State.DENY);
        region.setFlag(Flags.USE_ANVIL, StateFlag.State.DENY);
        region.setFlag(Flags.CHEST_ACCESS, StateFlag.State.DENY);
        region.setFlag(Flags.ITEM_FRAME_ROTATE, StateFlag.State.DENY);
        region.setFlag(Flags.ENTITY_ITEM_FRAME_DESTROY, StateFlag.State.DENY);
        region.setFlag(Flags.ENTITY_PAINTING_DESTROY, StateFlag.State.DENY);
        region.setFlag(Flags.RIDE, StateFlag.State.DENY);
        region.setFlag(Flags.DESTROY_VEHICLE, StateFlag.State.ALLOW);
        region.setFlag(Flags.PLACE_VEHICLE, StateFlag.State.DENY);

        // Protección de jugadores
        region.setFlag(Flags.PVP, StateFlag.State.ALLOW);
        region.setFlag(Flags.MOB_DAMAGE, StateFlag.State.ALLOW);
        region.setFlag(Flags.DAMAGE_ANIMALS, StateFlag.State.ALLOW);
        region.setFlag(Flags.FALL_DAMAGE, StateFlag.State.ALLOW);
        region.setFlag(Flags.HEALTH_REGEN, StateFlag.State.DENY);
        region.setFlag(Flags.HUNGER_DRAIN, StateFlag.State.ALLOW);
        region.setFlag(Flags.INVINCIBILITY, StateFlag.State.DENY);

        // Mobs
        region.setFlag(Flags.MOB_SPAWNING, StateFlag.State.ALLOW);
        region.setFlag(Flags.ENDER_BUILD, StateFlag.State.DENY);

        // Agricultura / naturaleza
        region.setFlag(Flags.CROP_GROWTH, StateFlag.State.ALLOW);
        region.setFlag(Flags.GRASS_SPREAD, StateFlag.State.ALLOW);
        region.setFlag(Flags.VINE_GROWTH, StateFlag.State.ALLOW);
        region.setFlag(Flags.MYCELIUM_SPREAD, StateFlag.State.DENY);
        region.setFlag(Flags.MUSHROOMS, StateFlag.State.DENY);
        region.setFlag(Flags.LEAF_DECAY, StateFlag.State.ALLOW);
        region.setFlag(Flags.SOIL_DRY, StateFlag.State.ALLOW);

        // Nieve / hielo
        region.setFlag(Flags.SNOW_FALL, StateFlag.State.DENY);
        region.setFlag(Flags.SNOW_MELT, StateFlag.State.DENY);
        region.setFlag(Flags.SNOWMAN_TRAILS, StateFlag.State.DENY);
        region.setFlag(Flags.ICE_FORM, StateFlag.State.DENY);
        region.setFlag(Flags.ICE_MELT, StateFlag.State.DENY);
        region.setFlag(Flags.FROSTED_ICE_FORM, StateFlag.State.DENY);
        region.setFlag(Flags.FROSTED_ICE_MELT, StateFlag.State.DENY);

        // Otros bloques / mecánicas
        region.setFlag(Flags.CORAL_FADE, StateFlag.State.DENY);
        region.setFlag(Flags.SCULK_GROWTH, StateFlag.State.ALLOW);
        region.setFlag(Flags.ROCK_GROWTH, StateFlag.State.ALLOW);
        region.setFlag(Flags.COPPER_FADE, StateFlag.State.DENY);
        region.setFlag(Flags.MOISTURE_CHANGE, StateFlag.State.DENY);
        region.setFlag(Flags.LIGHTNING, StateFlag.State.ALLOW);

        // End / Nether
        region.setFlag(Flags.RESPAWN_ANCHORS, StateFlag.State.DENY);
        region.setFlag(Flags.CHORUS_TELEPORT, StateFlag.State.ALLOW);
        region.setFlag(Flags.ENDERPEARL, StateFlag.State.ALLOW);
        region.setFlag(Flags.FIREWORK_DAMAGE, StateFlag.State.DENY);

        // Inventario / drops
        region.setFlag(Flags.ITEM_DROP, StateFlag.State.ALLOW);
        region.setFlag(Flags.ITEM_PICKUP, StateFlag.State.ALLOW);
        region.setFlag(Flags.EXP_DROPS, StateFlag.State.ALLOW);
        region.setFlag(Flags.POTION_SPLASH, StateFlag.State.ALLOW);

        // Movimiento / entrada y salida
        region.setFlag(Flags.ENTRY, StateFlag.State.ALLOW);
        region.setFlag(Flags.EXIT, StateFlag.State.ALLOW);
        region.setFlag(Flags.EXIT_VIA_TELEPORT, StateFlag.State.ALLOW);

        // Permitir únicamente a miembros.
        region.setFlag(Flags.BLOCK_PLACE, StateFlag.State.ALLOW);
        region.setFlag(Flags.BLOCK_PLACE.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.BLOCK_BREAK, StateFlag.State.ALLOW);
        region.setFlag(Flags.BLOCK_BREAK.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.INTERACT, StateFlag.State.ALLOW);
        region.setFlag(Flags.INTERACT.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.USE, StateFlag.State.ALLOW);
        region.setFlag(Flags.USE.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.USE_ANVIL, StateFlag.State.ALLOW);
        region.setFlag(Flags.USE_ANVIL.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.CHEST_ACCESS, StateFlag.State.ALLOW);
        region.setFlag(Flags.CHEST_ACCESS.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.ENTITY_ITEM_FRAME_DESTROY, StateFlag.State.ALLOW);
        region.setFlag(Flags.ENTITY_ITEM_FRAME_DESTROY.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.ENTITY_PAINTING_DESTROY, StateFlag.State.ALLOW);
        region.setFlag(Flags.ENTITY_PAINTING_DESTROY.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.RIDE, StateFlag.State.ALLOW);
        region.setFlag(Flags.RIDE.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.PLACE_VEHICLE, StateFlag.State.ALLOW);
        region.setFlag(Flags.PLACE_VEHICLE.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.TRAMPLE_BLOCKS, StateFlag.State.ALLOW);
        region.setFlag(Flags.TRAMPLE_BLOCKS.getRegionGroupFlag(), RegionGroup.MEMBERS);
        region.setFlag(Flags.PISTONS, StateFlag.State.ALLOW);
        region.setFlag(Flags.PISTONS.getRegionGroupFlag(), RegionGroup.MEMBERS);


    }
    private void copyRegionData(ProtectedRegion oldRegion, ProtectedRegion newRegion) {

        /*
         * Flags
         */
        oldRegion.getFlags()
                .forEach((flag, value) -> {

                    @SuppressWarnings("unchecked")
                    Flag<Object> typedFlag =
                            (Flag<Object>) flag;

                    newRegion.setFlag(
                            typedFlag,
                            value
                    );
                });

        /*
         * Members
         */
        oldRegion.getMembers()
                .getUniqueIds()
                .forEach(
                        uuid ->
                                newRegion
                                        .getMembers()
                                        .addPlayer(uuid)
                );

        /*
         * Groups de miembros
         */
        oldRegion.getMembers()
                .getGroups()
                .forEach(
                        group ->
                                newRegion
                                        .getMembers()
                                        .addGroup(group)
                );

        /*
         * Owners
         */
        oldRegion.getOwners()
                .getUniqueIds()
                .forEach(
                        uuid ->
                                newRegion
                                        .getOwners()
                                        .addPlayer(uuid)
                );

        /*
         * Groups de owners
         */
        oldRegion.getOwners()
                .getGroups()
                .forEach(
                        group ->
                                newRegion
                                        .getOwners()
                                        .addGroup(group)
                );

        /*
         * Priority
         */
        newRegion.setPriority(
                oldRegion.getPriority()
        );

        /*
         * Parent
         *
         * Si posteriormente vas a utilizar
         * regiones padre/hijo, aquí debemos
         * resolver el parent contra el nuevo
         * RegionManager.
         */
    }
}