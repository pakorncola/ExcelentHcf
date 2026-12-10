package pk.cola.excelentHcf;


import com.sk89q.worldguard.protection.managers.RegionManager;
import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.registry.NamespacedRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import pk.cola.excelentHcf.Claims.ManagerRegion;
import pk.cola.excelentHcf.Claims.Wand;
import pk.cola.excelentHcf.Classes.ClassArmorService;
import pk.cola.excelentHcf.Classes.ClassAttributeService;
import pk.cola.excelentHcf.Classes.PlayerClassService;
import pk.cola.excelentHcf.Comandos.Faction.Admin.FactionAdminCommand;
import pk.cola.excelentHcf.Comandos.Faction.User.FactionUserCommand;
import pk.cola.excelentHcf.Aplicaciones.ApplicationFaction;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.CustomPotions.CustomPotionEffectListener;
import pk.cola.excelentHcf.CustomPotions.CustomPotionEffectManager;
import pk.cola.excelentHcf.CustomPotions.PotionsCustom;
import pk.cola.excelentHcf.Eventos.ClasesEvents;
import pk.cola.excelentHcf.Eventos.CombatEvents;
import pk.cola.excelentHcf.Eventos.FactionEvents;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionDtr;
import pk.cola.excelentHcf.Faction.InvitationManager;
import pk.cola.excelentHcf.Hooks.DiscordSRVHook;
import pk.cola.excelentHcf.Hooks.PlaceHolderAPIHook;
import pk.cola.excelentHcf.Hooks.UltimateLoggerHook;
import pk.cola.excelentHcf.Hooks.VaultHook;
import pk.cola.excelentHcf.Memory.FactionDtrMemory;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Repositorios.FactionRepository;
import pk.cola.excelentHcf.Servicios.ConfigService;
import pk.cola.excelentHcf.Servicios.DtrRegenerationService;
import pk.cola.excelentHcf.Servicios.HomeTeleportService;
import pk.cola.excelentHcf.Stats.StatsManager;
import pk.cola.excelentHcf.Storage.FactionStorage;
import pk.cola.excelentHcf.scheduler.InvitationExpirationScheduler;
import pk.cola.excelentHcf.scheduler.SchedulerManager;

import java.util.Collection;
import java.util.Optional;

public final class ExcelentHcf extends JavaPlugin {

    private static ApplicationFaction aplicationFaction;
    private static ExcelentHcf instance;
    private static FactionStorage factionStorage;
    private SchedulerManager schedulerManager;
    private static ManagerRegion managerRegion;
    private static HomeTeleportService homeTeleportService;
    private static DtrRegenerationService dtrRegenerationService;
    private static ClassAttributeService classAttributeService;
    private static ClassArmorService classArmorService;
    private static AuraSkillsApi auraSkills;
    private static CustomPotionEffectManager customPotionEffectManager;
    /*private RogueStealthAbility rogueStealthAbility;**/


    @Override
    public void onEnable() {
        instance = this;
        VaultHook.register();
        if (Bukkit.getPluginManager().getPlugin("DiscordSRV") != null){
            DiscordSRVHook.register();
        }
        UltimateLoggerHook.loadCustomRegistry();
        FactionUserCommand.register();
        FactionAdminCommand.register();


        factionStorage = new FactionStorage(getDataFolder().toPath());

        managerRegion = new ManagerRegion(Bukkit.getWorld(getConfigService().getConfig().getFaction().getWorldClaims()));



        Wand.init(this);



        schedulerManager = new SchedulerManager(this);
        schedulerManager.register(new InvitationExpirationScheduler(InvitationManager.getInstance()), 20L, 20L);
        homeTeleportService = new HomeTeleportService(this,schedulerManager);
        dtrRegenerationService = new DtrRegenerationService(this,schedulerManager,factionStorage.getConfigService().getConfig());


        this.getServer().getPluginManager().registerEvents(
                new FactionEvents(FactionRepository.getInstance(),
                        managerRegion,factionStorage.getConfigService().getConfig(),homeTeleportService,dtrRegenerationService,this), this);

        classAttributeService = new ClassAttributeService(this,factionStorage.getConfigService().getConfig().getClasses());
        classArmorService = new ClassArmorService(this);

        aplicationFaction = new ApplicationFaction(homeTeleportService);
        aplicationFaction.loadFactions();


        initializeRegeneration();
        PlaceHolderAPIHook.registerPapiHook(homeTeleportService);


        this.getServer().getPluginManager().registerEvents(new ClasesEvents(this,classArmorService,classAttributeService,factionStorage),this);

        auraSkills = AuraSkillsApi.get();
        NamespacedRegistry registry = auraSkills.useRegistry("hcf", getDataFolder());
        registry.registerTrait(StatsManager.Fuerza);
        registry.registerStat(StatsManager.FISICAL_DAMAGE);
        registry.registerStat(StatsManager.FISICAL_RESISTANCE_PORCENTUAL);
        registry.registerStat(StatsManager.FISICAL_RESISTANCE_PLANO);

        registry.registerTrait(StatsManager.Presicion);
        registry.registerStat(StatsManager.PROYECTIL_DAMAGE);
        registry.registerStat(StatsManager.PROYECTIL_RESISTANCE_PORCENTUAL);
        registry.registerStat(StatsManager.PROYECTIL_RESISTANCE_PLANO);

        customPotionEffectManager = new CustomPotionEffectManager(this);



        getServer().getPluginManager().registerEvents(new CustomPotionEffectListener(customPotionEffectManager), this);
        PotionsCustom.registryAllPotionsCustom(this,customPotionEffectManager);
        customPotionEffectManager.start();



        this.getServer().getPluginManager().registerEvents(new CombatEvents(this),this);

        /* rogueStealthAbility = new RogueStealthAbility(this);


        getServer().getPluginManager().registerEvents(
                rogueStealthAbility,
                this
        );
        rogueStealthAbility.start();*/





    }

    @Override
    public void onDisable() {
        if (Bukkit.getPluginManager().getPlugin("DiscordSRV") != null){
            DiscordSRVHook.unregister();
        }
        if (customPotionEffectManager != null) {
            customPotionEffectManager.shutdown();
        }
        schedulerManager.cancelAll();
        if (homeTeleportService != null) {
            homeTeleportService.cancelAll();
        }
        /*if (rogueStealthAbility != null) {
            rogueStealthAbility.shutdown();
        }*/
        InvitationManager.getInstance().clear();
    }
    public static ExcelentHcf getInstance() {
        return instance;
    }
    public static ApplicationFaction getAplicationFaction(){
        return aplicationFaction;

    }
    public void initializeRegeneration() {
        Collection<Faction> factions = FactionMemory.getInstance().getFactionSet();
        PluginConfig config = factionStorage.getConfigService().getConfig();
        int initialDtr = config.getFaction().getDtr().getInicial();
        int memberDtr = config.getFaction().getDtr().getPorMiembro();
        for (Faction faction : factions) {

            Optional<FactionDtr> dtr = FactionDtrMemory.getInstance().getFactionDtrByIDFaction(faction.getId());
            int sizeMembers = FactionMemberMemory.getInstance().getMembersByFactionId(faction.getId()).size();


            if (dtr.isEmpty()) {
                continue;
            }

            if (dtr.get().getDtr() <= initialDtr +  (sizeMembers * memberDtr)) {
                dtrRegenerationService.startRegeneration(faction);
            } else {
                dtr.get().setRegen(false);
            }
        }
    }

    public static DtrRegenerationService getDtrRegenerationService() {
        return dtrRegenerationService;
    }

    public static HomeTeleportService getHomeTeleportService(){return homeTeleportService;}
    public static ConfigService getConfigService(){
        return factionStorage.getConfigService();
    }
    public static FactionStorage getFactionStorage() {
        return factionStorage;
    }
    public static ManagerRegion getManagerRegion(){return managerRegion; }
    public static ClassAttributeService getClassAttributeService(){return classAttributeService;}
    public static ClassArmorService getClassArmorService(){return classArmorService;}
    public static AuraSkillsApi getAuraSkillsApi(){return auraSkills;}
    public static CustomPotionEffectManager getCustomPotionEffectManager() {
        return customPotionEffectManager;
    }
    /*public static PvPManager getPvpmanager(){return pvpmanager;}*/


}
