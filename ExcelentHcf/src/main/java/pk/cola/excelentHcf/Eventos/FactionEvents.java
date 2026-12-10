package pk.cola.excelentHcf.Eventos;

import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import pk.cola.excelentHcf.Claims.*;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Faction.Estados.RolesFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.FactionEvents.FactionActionContext;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Repositorios.FactionRepository;
import pk.cola.excelentHcf.Servicios.DtrRegenerationService;
import pk.cola.excelentHcf.Servicios.FactionStorageService;
import pk.cola.excelentHcf.Servicios.HomeTeleportService;

import java.time.Duration;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

public class FactionEvents implements Listener {
    private final FactionRepository repository;
    private final ManagerRegion managerRegion;
    private final PluginConfig config;
    private final HomeTeleportService homeTeleportService;
    private final DtrRegenerationService dtrRegenerationService;
    private final Plugin plugin;


    public FactionEvents(FactionRepository repository, ManagerRegion managerRegion, PluginConfig config, HomeTeleportService homeTeleportService, DtrRegenerationService dtrRegenerationService, Plugin plugin) {
        this.repository = repository;
        this.managerRegion = managerRegion;
        this.config = config;
        this.homeTeleportService = homeTeleportService;
        this.dtrRegenerationService = dtrRegenerationService;
        this.plugin = plugin;
    }
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!homeTeleportService.isPending(player.getUniqueId()))return;


        if (event.getFinalDamage() <= 0) {
            return;
        }

        EntityDamageEvent.DamageCause cause = event.getCause();

        // Daños que no cancelan el teletransporte.
        if (cause == EntityDamageEvent.DamageCause.DROWNING
                || cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                || cause == EntityDamageEvent.DamageCause.HOT_FLOOR
                || cause == EntityDamageEvent.DamageCause.LAVA) {
            return;
        }

        homeTeleportService.cancel(
                player.getUniqueId(),
                "§cTeletransporte cancelado: recibiste daño."
        );
    }
    @EventHandler(ignoreCancelled = true)
    public void playerDeath(PlayerDeathEvent event){
        Player player = event.getPlayer();
        if (!repository.isMemberInFaction(player)){
            return;
        }
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(player).get().getFactionID()).get();
        FactionDtr dtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId()).get();


        int deathLoss = config.getFaction().getDtr().getPerdidaPorMuerte();

        dtr.setDtr(dtr.getDtr() - deathLoss);
        FactionStorageService.getInstance().modifyDtrFaction(faction,dtr,player);
        int maximo = config.getFaction().getDtr().getNegativo().getMaximo();

        if (dtr.getDtr() <= 0){
            ExcelentHcf.getManagerRegion().enableRaid(faction);
            dtr.setRaid(true);
        }

        if (dtr.getDtr() <= maximo){
            for (FactionMember factionMember: FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId())){
                OfflinePlayer offLineMember = Bukkit.getOfflinePlayer(factionMember.getPlayerID());
                BanList.Type type = BanList.Type.NAME;
                BanList banList = plugin.getServer().getBanList(type);
                banList.addBan(offLineMember.getName(), "Has sido Baneado porque tu Faction Murio Demaciado", config.getFaction().getDtr().getNegativo().getTiempoBan(), null);

            }
        }

        dtrRegenerationService.onFactionDeath(faction, dtr);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMoveVoid(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        int y = player.getLocation().getBlockY();
        World world = player.getWorld();


        if (world.getName().equalsIgnoreCase("lobby") && y <= 140 ){
            Location location = new Location(world,-6,213,360,-90,0);

            player.teleport(location);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!homeTeleportService.isPending(player.getUniqueId()))return;
        Location from = event.getFrom();
        Location to = event.getTo();

        if (to == null) {
            return;
        }

        // Solo cancelar si cambia de mundo o de bloque.
        boolean changedBlock =
                !from.getWorld().getUID().equals(to.getWorld().getUID())
                        || from.getBlockX() != to.getBlockX()
                        || from.getBlockY() != to.getBlockY()
                        || from.getBlockZ() != to.getBlockZ();

        if (!changedBlock) {
            return;
        }



        homeTeleportService.cancel(
                player.getUniqueId(),
                "§cTeletransporte cancelado: te moviste de bloque."
        );
    }
    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (!homeTeleportService.isPending(player.getUniqueId())) {
            return;
        }

        homeTeleportService.cancel(
                player.getUniqueId(),
                "§cTeletransporte cancelado: has sido teletransportado."
        );
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        homeTeleportService.cancel(
                event.getPlayer().getUniqueId(),
                null
        );
    }
    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        cancelTeleport(
                event.getPlayer(),
                "§cTeletransporte cancelado: has interactuado con algo."
        );
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }

        cancelTeleport(
                player,
                "§cTeletransporte cancelado: has atacado a una entidad."
        );
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        cancelTeleport(
                event.getPlayer(),
                "§cTeletransporte cancelado: has interactuado con una entidad."
        );
    }

    private void cancelTeleport(Player player, String reason) {
        if (!homeTeleportService.isPending(player.getUniqueId())) {
            return;
        }

        homeTeleportService.cancel(player.getUniqueId(), reason);
    }

    @EventHandler
    public void DropWand(PlayerDropItemEvent e){

        if (Wand.isClaimWand(e.getItemDrop().getItemStack())){
            e.setCancelled(true);
        }

    }
    @EventHandler
    public void DeathWithWand(PlayerDeathEvent e){

        if (e.getEntity().getInventory().contains(Wand.create())){
            e.getEntity().getInventory().remove(Wand.create());
            e.getDrops().remove(Wand.create());
        }
    }
    @EventHandler
    public void ClearWandTeleportWolrd(PlayerChangedWorldEvent e){
        e.getPlayer().getInventory().remove(Wand.create());
    }

    @EventHandler
    public void selectorWand(PlayerInteractEvent e) {
        ItemStack item = e.getItem();

        if (!Wand.isClaimWand(item)) {
            return;
        }

        Player player = e.getPlayer();

        if (!repository.isMemberInFaction(player)) {
            player.getInventory().remove(Wand.create());
            return;
        }

        if (repository.getRolByPlayerOffline(player) != RolesFaction.LEADER){
            player.getInventory().remove(Wand.create());
            return;
        }


        if (player.getInventory().getItemInOffHand().getType() == Material.SHIELD) {
            player.sendMessage("§cNo uses nada en la segunda mano!");
            e.setCancelled(true);
            return;
        }

        Action action = e.getAction();
        Faction faction = FactionMemory.getInstance().getFactionbyId(FactionMemberMemory.getInstance().getMemberPlayer(player).get().getFactionID()).get();

        if (managerRegion.exists(faction)){
            player.sendMessage("§cYa existe la region!");
            player.getInventory().remove(Wand.create());
            return;
        }
        if (!repository.isDtrMax(faction)){
            player.sendMessage("§cNo tienes el DTR al maximo!");
            player.getInventory().remove(Wand.create());
            return;
        }


        // Primera posición: clic izquierdo sobre un bloque.
        if (action == Action.LEFT_CLICK_BLOCK) {
            e.setCancelled(true);

            if (e.getClickedBlock() != null) {
                selectPosition(player, e.getClickedBlock().getLocation(), faction,PositionClaim.POS1 );
            }
            return;
        }

        // Segunda posición: clic derecho sobre un bloque.
        if (action == Action.RIGHT_CLICK_BLOCK) {
            e.setCancelled(true);

            if (player.isSneaking()) {
                return;
            }

            if (e.getClickedBlock() != null) {
                selectPosition(player, e.getClickedBlock().getLocation(), faction,PositionClaim.POS2);
            }
            return;
        }

        // Clic derecho al aire agachado: ejecutar el claim.
        if (action == Action.RIGHT_CLICK_AIR && player.isSneaking() == true) {
            e.setCancelled(true);
            createClaim(player,faction);
        }
    }
    private void selectPosition(Player p, Location location, Faction faction, PositionClaim pos) {
        Optional<ProtectedRegion> protectedRegion = managerRegion.getRegion(faction);

        // La facción ya tiene un claim creado en WorldGuard.
        if (protectedRegion.isPresent()) {
            p.getInventory().remove(Wand.create());
            p.sendMessage("No puedes claimear teniendo un claim.");
            return;
        }

        // No permitir seleccionar cerca de otro claim.
        if (managerRegion.isLocationRegion(location)) {
            p.sendMessage(
                    "No puedes claimear cerca de otro claim. Distancia mínima: "
                            + config.getFaction().getClaim().getSeparationClaimsBlocks()
                            + " bloques."
            );
            return;
        }

        PositionClaim oppositePos = pos.reversePos();

        // Si la posición opuesta existe, validar el rectángulo
        // antes de reemplazar la posición actual.
        if (ClaimManager.hasPosition(faction, oppositePos)) {

            if (!ClaimManager.validNewPositionSides(faction, pos, location)) {
                p.sendMessage("Los lados del claim no cumplen con los límites permitidos");
                p.sendMessage("ancho//largo minimo: " + config.getFaction().getClaim().getSide().getMinSide1() +
                        " ancho//largo maximo: " +config.getFaction().getClaim().getSide().getMaxSide1());

                return;
            }

            if (!ClaimManager.validNewPositionArea(faction, pos, location)) {
                p.sendMessage("El área del claim no cumple con los límites permitidos.");
                return;
            }
        }

        // Guardar únicamente después de superar las validaciones.
        ClaimManager.savePos(faction, location.getBlock(), pos);

        p.sendMessage("Posición " + pos + " seleccionada: " + location.getBlockX() + ", " + location.getBlockZ());
    }
    public void createClaim(Player player, Faction faction) {
        // 1. Comprobar que ambas posiciones existen.
        if (!ClaimManager.hasBothPositions(faction)) {
            player.sendMessage("Debes seleccionar las dos posiciones del claim.");
            return;
        }

        // 2. Obtener las dos posiciones seleccionadas.
        Claim claim = ClaimManager.getClaim(faction);

        // 3. Validar los lados.
        if (!ClaimManager.validClaimSides(faction)) {
            player.sendMessage("Los lados del claim no cumplen los límites permitidos.");
            return;
        }

        // 4. Validar el área.
        if (!ClaimManager.validClaimArea(faction)) {
            player.sendMessage("El área del claim no cumple los límites permitidos.");
            return;
        }

        // 5. Comprobar la separación de TODO el rectángulo.
        if (managerRegion.hasRegionWithinSeparation(claim,
                config.getFaction().getClaim().getSeparationClaimsBlocks())) {
            player.sendMessage("El claim debe mantener la separación mínima de "
                    + config.getFaction().getClaim().getSeparationClaimsBlocks()
                    + " bloques respecto a otras regiones.");
            return;
        }
        player.sendMessage("todo correcto bro");
        player.getInventory().remove(Wand.create());
        managerRegion.createRegion(faction,claim.getMinimumPoint(),claim.getMaximumPoint());
        pk.cola.excelentHcf.FactionEvents.FactionEvents.action(
                new FactionActionContext(

                        FactionActionType.CLAIM,

                        FactionActorType.PLAYER,

                        player.getUniqueId(),
                        player.getName(),

                        faction.getId(),
                        faction.getNombreMemory(),

                        null,
                        null,

                        claim.getMinimumPoint().toString()+"/"+claim.getMaximumPoint().toString(),

                        Map.of()
                )
        );
    }

}
