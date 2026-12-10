package pk.cola.excelentHcf.Eventos;

import dev.aurelium.auraskills.api.user.SkillsUser;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pk.cola.excelentHcf.Classes.Bard.BardItem;
import pk.cola.excelentHcf.Classes.Mague.MageItem;
import pk.cola.excelentHcf.Config.PluginConfig;
import pk.cola.excelentHcf.CustomPotions.ActiveCustomPotionEffect;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.ExcelentHcfBootstrap;
import pk.cola.excelentHcf.Memory.PlayerClassMemory;
import pk.cola.excelentHcf.Player.PlayerClassData;
import pk.cola.excelentHcf.Repositorios.FactionRepository;
import pk.cola.excelentHcf.Stats.StatsManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class CombatEvents implements Listener {
    private static final PluginConfig config = ExcelentHcf.getConfigService().getConfig();
    private final JavaPlugin plugin;

    private static final double HEALTH_THRESHOLD = 6.0;

    private static final int ABSORPTION_DURATION_TICKS = 20 * 10;
    private static final int ABSORPTION_AMPLIFIER = 4;

    private static final long COOLDOWN_MILLIS = 60_000L;


    private static final Map<UUID, Long> cooldownsDiamond = new HashMap<>();
    private static final Map<UUID, Long> cooldownsRogue = new HashMap<>();


    public CombatEvents(JavaPlugin plugin) {
        this.plugin = plugin;
    }


    @EventHandler
    public void DamagePlayerNotEntity(EntityDamageEvent e){
        EntityDamageEvent.DamageCause cause = e.getCause();

        if (cause == EntityDamageEvent.DamageCause.CONTACT || cause == EntityDamageEvent.DamageCause.SUFFOCATION) e.setCancelled(true);
    }


    @EventHandler
    public void DamagePlayer(EntityDamageByEntityEvent e){
        EntityDamageEvent.DamageCause cause = e.getCause();
        if (e.getEntity() instanceof Player defensor) {


            Entity damager = e.getDamager();
            Player atacante = null;

            // Ataques cuerpo a cuerpo.
            if (damager instanceof Player atacador) {
                if (cause == EntityDamageEvent.DamageCause.ENTITY_ATTACK || cause == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK){
                    PlayerClassMemory playerClassMemory = PlayerClassMemory.instance();


                    PlayerClassData atacadorClass = playerClassMemory.getMemberClassPlayer(atacador).orElse(null);

                    PlayerClassData defensorClass = playerClassMemory.getMemberClassPlayer(defensor).orElse(null);

                    double damagePhysicalBonus = 0.0;
                    double damagePhysicalReduction = 0.0;

                    if (atacadorClass != null && atacadorClass.getClassId() != null) {
                        var classConfig = config.getClass(atacadorClass.getClassId());

                        if (classConfig != null && classConfig.getCombat() != null) {
                            damagePhysicalBonus = classConfig.getCombat().getPhysicalDamageBonus();
                        }
                    }

                    if (defensorClass != null && defensorClass.getClassId() != null) {
                        var classConfig = config.getClass(defensorClass.getClassId());

                        if (classConfig != null && classConfig.getCombat() != null) {
                            damagePhysicalReduction = classConfig.getCombat().getPhysicalDamageReduction();
                        }
                    }

                    double damageGeneral = e.getDamage();

                    double damageClassModifer_attackBonnus = damagePhysicalBonus - damagePhysicalReduction;


                    double bardBuff = 0;
                    double mageDebuff = 0;

                    if (FactionRepository.getInstance().isMemberInFaction(atacador)){
                        for (Player player: getNearbyPlayers(atacador,config.getRadioBardEffect())){
                            if ("bard".equalsIgnoreCase(
                                    playerClassMemory.getMemberClassPlayer(player)
                                            .get().getClassId()
                            ) && FactionRepository.getInstance().isMembersEqualsFaction(player,atacador)){
                                Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                                Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                                BardItem bardItemMainHand = BardItem.fromMaterial(materialMainHand);
                                BardItem bardItemOffHand = BardItem.fromMaterial(materialOffHand);

                                if (bardItemMainHand != null) {
                                    if (bardItemMainHand == BardItem.DamageFisicoBuff) {
                                        bardBuff += config.getBardConfig().getDamageFisicoBuff();
                                    }
                                }
                                if (bardItemOffHand != null) {
                                    if (bardItemOffHand == BardItem.DamageFisicoBuff){
                                        bardBuff += config.getBardConfig().getDamageFisicoBuff();
                                    }
                                }
                                break;
                            }

                        }
                    }
                    for (Player player: getNearbyPlayers(atacador,config.getRadioMageEffect())){
                        if ("mage".equalsIgnoreCase(
                                playerClassMemory.getMemberClassPlayer(player)
                                        .get().getClassId()
                        )
                                && !FactionRepository.getInstance().isMembersEqualsFaction(player,atacador)){
                            Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                            Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                            MageItem mageItemMainHand = MageItem.fromMaterial(materialMainHand);
                            MageItem mageItemOffHand = MageItem.fromMaterial(materialOffHand);

                            if (mageItemMainHand != null) {
                                if (mageItemMainHand == MageItem.DamageFisicoDebuff) {
                                    mageDebuff += config.getMageConfig().getDamageFisicoDebuff();
                                }
                            }
                            if (mageItemOffHand != null) {
                                if (mageItemOffHand == MageItem.DamageFisicoDebuff){
                                    mageDebuff += config.getMageConfig().getDamageFisicoDebuff();
                                }
                            }
                            break;
                        }
                    }
                    double damageByBardAndMage = bardBuff-mageDebuff;

                    double atacadorPotionDamage = 0;
                    double defensorPotionResistance = 0;

                    PotionEffect atacadorPotionEffectDamageFisico = atacador.getPotionEffect(PotionEffectType.STRENGTH);
                    if (atacadorPotionEffectDamageFisico != null){
                        damageGeneral -=3;
                        atacadorPotionDamage = 0.2 * (atacadorPotionEffectDamageFisico.getAmplifier() + 1);
                    }

                    PotionEffect defensorPotionEffectDamageFisico = defensor.getPotionEffect(PotionEffectType.RESISTANCE);
                    if (defensorPotionEffectDamageFisico != null){
                        defensorPotionResistance = 0.2 * (defensorPotionEffectDamageFisico.getAmplifier() + 1);
                    }

                    double damageByPotions = atacadorPotionDamage - defensorPotionResistance;


                    //ppitems

                    //encantamientos
                    double atacador_enchant_damage = 0;
                    double defensor_enchant_defensaPlana = 0;
                    double defensor_enchant_defensaPorcentual = 0;

                    Enchantment fisicalDamage = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ENCHANTMENT)
                            .get(ExcelentHcfBootstrap.FISICAL_DAMAGE_KEY);

                    Enchantment fisicalDefensePlano = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ENCHANTMENT)
                            .get(ExcelentHcfBootstrap.FISICAL_DEFENSE_PLANO);

                    Enchantment fisicalDefensePorcentual = RegistryAccess.registryAccess()
                            .getRegistry(RegistryKey.ENCHANTMENT)
                            .get(ExcelentHcfBootstrap.FISICAL_DEFENSE_PORCENTUAL);

                    ItemStack item = atacador.getInventory().getItemInMainHand();
                    int nivel = item.getEnchantmentLevel(fisicalDamage);

                    if (nivel > 0) {
                        atacador_enchant_damage = nivel;
                    }

                    for (ItemStack armorPiece : defensor.getInventory().getArmorContents()) {
                        if (armorPiece == null || armorPiece.getType().isAir()) {
                            continue;
                        }
                        int levelPlano = armorPiece.getEnchantmentLevel(fisicalDefensePlano);
                        int levelPorcentual = armorPiece.getEnchantmentLevel(fisicalDefensePorcentual);

                        if (levelPlano > 0) {
                            defensor_enchant_defensaPlana += levelPlano;
                        }
                        if (levelPorcentual > 0) {
                            defensor_enchant_defensaPorcentual += levelPorcentual;
                        }
                    }
                    defensor_enchant_defensaPlana *= 0.2;


                    double damagePlanoAtacadorDefensorEnchant = atacador_enchant_damage - defensor_enchant_defensaPlana;





                    //atributos
                    SkillsUser atacadorAttributos = ExcelentHcf.getAuraSkillsApi().getUser(atacador.getUniqueId());
                    double atacadorStat_danoFisico = atacadorAttributos.getStatLevel(StatsManager.FISICAL_DAMAGE);


                    bardBuff = 0;
                    mageDebuff = 0;
                    double diamondBuff = 0;

                    Player diamondPlayer = null;
                    if (FactionRepository.getInstance().isMemberInFaction(defensor)){
                        for (Player player: getNearbyPlayers(defensor,config.getRadioDiamondEffect())){
                            player.sendMessage("jugador");
                            if ("diamond".equalsIgnoreCase(
                                    playerClassMemory.getMemberClassPlayer(player)
                                            .get().getClassId()) && FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                                player.sendMessage("XD");
                                diamondBuff = 0.2;

                                diamondPlayer = player;
                                break;
                            }

                        }
                    }
                    if (FactionRepository.getInstance().isMemberInFaction(defensor)){
                        for (Player player: getNearbyPlayers(defensor,config.getRadioBardEffect())){
                            if ("Bard".equalsIgnoreCase(
                                    playerClassMemory.getMemberClassPlayer(player)
                                            .get().getClassId()
                            ) && FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                                Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                                Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                                BardItem bardItemMainHand = BardItem.fromMaterial(materialMainHand);
                                BardItem bardItemOffHand = BardItem.fromMaterial(materialOffHand);

                                if (bardItemMainHand != null) {
                                    if (bardItemMainHand == BardItem.ResistenceFisicoBuff) {
                                        bardBuff += config.getBardConfig().getResistanceFisicoBuff();
                                    }
                                }
                                if (bardItemOffHand != null) {
                                    if (bardItemOffHand == BardItem.ResistenceFisicoBuff){
                                        bardBuff += config.getBardConfig().getResistanceFisicoBuff();
                                    }
                                }
                                break;
                            }

                        }
                    }
                    for (Player player: getNearbyPlayers(defensor,config.getRadioMageEffect())){
                        if ("Mage".equalsIgnoreCase(
                                playerClassMemory.getMemberClassPlayer(player)
                                        .get().getClassId()
                        ) && !FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                            Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                            Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                            MageItem mageItemMainHand = MageItem.fromMaterial(materialMainHand);
                            MageItem mageItemOffHand = MageItem.fromMaterial(materialOffHand);

                            if (mageItemMainHand != null) {
                                if (mageItemMainHand == MageItem.VulnerabilityDebuff) {
                                    mageDebuff += config.getMageConfig().getVulnerabilityFisicoDebuff();
                                }
                            }
                            if (mageItemOffHand != null) {
                                if (mageItemOffHand == MageItem.VulnerabilityDebuff){
                                    mageDebuff += config.getMageConfig().getVulnerabilityFisicoDebuff();
                                }
                            }
                            break;
                        }
                    }
                    double defenseByBardAndMage = bardBuff-mageDebuff - diamondBuff;

                    SkillsUser defensorAttributos = ExcelentHcf.getAuraSkillsApi().getUser(defensor.getUniqueId());
                    double defensorStat_resistenciaFisicaPorcentual = defensorAttributos.getStatLevel(StatsManager.FISICAL_RESISTANCE_PORCENTUAL);
                    double defensorStat_resistenciaFisicaPlano= defensorAttributos.getStatLevel(StatsManager.FISICAL_RESISTANCE_PLANO) * 0.1;

                    if ("rogue".equalsIgnoreCase(
                            playerClassMemory.getMemberClassPlayer(atacador)
                                    .get().getClassId())){
                        ItemStack weapon = atacador.getInventory().getItemInMainHand();

                        if (weapon.getType() == Material.GOLDEN_SWORD) {
                            long now = System.currentTimeMillis();

                            Long cooldownExpiry = cooldownsRogue.get(atacador.getUniqueId());

                            if (cooldownExpiry == null || now >= cooldownExpiry) {


                                if (cooldownExpiry != null) {
                                    cooldownsRogue.remove(atacador.getUniqueId());
                                }

                                // Registrar el nuevo cooldown.
                                cooldownsRogue.put(atacador.getUniqueId(), now + COOLDOWN_MILLIS);
                                double missingHealth = Math.max(0.0, defensor.getAttribute(Attribute.MAX_HEALTH).getValue() - defensor.getHealth());


                                damageGeneral += missingHealth  ;
                                damageGoldenSword(atacador,weapon);
                            }
                        }
                    }

                    double damageFinal = ((damageGeneral + atacadorStat_danoFisico + damagePlanoAtacadorDefensorEnchant - defensorStat_resistenciaFisicaPlano)
                            * (1 + (damageClassModifer_attackBonnus + damageByBardAndMage + damageByPotions +defenseByBardAndMage)))
                            * ( 1 - ((0.03*defensorStat_resistenciaFisicaPorcentual) + ( 0.01 * defensor_enchant_defensaPorcentual)));

                    damageFinal = Math.round(damageFinal * 100.0) / 100.0;

                    atacador.sendMessage("damageFinal" + damageFinal);
                    atacador.sendMessage("damageGeneral" + damageGeneral);
                    atacador.sendMessage("atacadorStat_danoFisico" + atacadorStat_danoFisico);
                    atacador.sendMessage("damageClassModifer_attackBonnus" + damageClassModifer_attackBonnus);
                    atacador.sendMessage("damagePlanoAtacadorDefensorEnchant" + damagePlanoAtacadorDefensorEnchant);
                    atacador.sendMessage("defensorStat_resistenciaFisicaPlano" + defensorStat_resistenciaFisicaPlano);
                    atacador.sendMessage("damageByBardAndMage" + damageByBardAndMage);
                    atacador.sendMessage("damageByPotions" + damageByPotions);
                    atacador.sendMessage("defenseByBardAndMage" + defenseByBardAndMage);
                    atacador.sendMessage("defensor_enchant_defensaPorcentual" + defensor_enchant_defensaPorcentual);
                    atacador.sendMessage("defensorStat_resistenciaFisicaPorcentual" +defensorStat_resistenciaFisicaPorcentual);

                    if (damageFinal <= 0){ e.setCancelled(true); return;};

                    if ("diamond".equalsIgnoreCase(
                            playerClassMemory.getMemberClassPlayer(defensor)
                                    .get().getClassId())){
                        double projectedHealth = defensor.getHealth() - damageFinal;

                        if (projectedHealth > 0.0
                                && projectedHealth <= HEALTH_THRESHOLD) {

                            UUID playerId = defensor.getUniqueId();
                            long now = System.currentTimeMillis();

                            Long cooldownExpiry = cooldownsDiamond.get(playerId);

                            // Si el cooldown sigue activo, no ejecutar la habilidad.
                            if (cooldownExpiry == null || now >= cooldownExpiry) {

                                // Limpiar la entrada anterior si el cooldown expiró.
                                if (cooldownExpiry != null) {
                                    cooldownsDiamond.remove(playerId);
                                }

                                // Registrar el nuevo cooldown.
                                cooldownsDiamond.put(playerId, now + COOLDOWN_MILLIS);

                                defensor.addPotionEffect(
                                        new PotionEffect(
                                                PotionEffectType.ABSORPTION,
                                                ABSORPTION_DURATION_TICKS,
                                                ABSORPTION_AMPLIFIER
                                        ),
                                        true
                                );
                            }
                        }
                    }

                    double absorption = defensor.getAbsorptionAmount();
                    double damage = damageFinal;

                    double absorbedDamage = Math.min(absorption, damage);
                    defensor.setAbsorptionAmount(absorption - absorbedDamage);

                    damage -= absorbedDamage;



                    e.setDamage(EntityDamageEvent.DamageModifier.RESISTANCE, 0);
                    e.setDamage(EntityDamageEvent.DamageModifier.ABSORPTION,0);
                    e.setDamage(EntityDamageEvent.DamageModifier.ARMOR,0);
                    e.setDamage(EntityDamageEvent.DamageModifier.INVULNERABILITY_REDUCTION,0);
                    e.setDamage(damage);


                    if (diamondPlayer != null){
                        diamondPlayer.sendMessage("daño: " + (damageFinal * 0.2));
                        diamondPlayer.damage(damageFinal * 0.2);}
                    //ta bien creo
                    return;
                }

                return;
            }
            // Ataques de arco o ballesta.
            if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player atacador) {

                atacante = atacador;

                if (!(projectile instanceof Arrow)) {
                    return;
                }

                double damageBase = 7.0;
                PlayerClassMemory playerClassMemory = PlayerClassMemory.instance();

                PlayerClassData atacadorClass = playerClassMemory.getMemberClassPlayer(atacador).orElse(null);
                PlayerClassData defensorClass = playerClassMemory.getMemberClassPlayer(defensor).orElse(null);

                double damageProyectilBonus = 0.0;
                double damageProyectilReduction = 0.0;

                if (atacadorClass != null && atacadorClass.getClassId() != null) {
                    var classConfig = config.getClass(atacadorClass.getClassId());

                    if (classConfig != null && classConfig.getCombat() != null) {
                        damageProyectilBonus = classConfig.getCombat().getProjectileDamageBonus();
                    }
                }

                if (defensorClass != null && defensorClass.getClassId() != null) {
                    var classConfig = config.getClass(defensorClass.getClassId());

                    if (classConfig != null && classConfig.getCombat() != null) {
                        damageProyectilReduction = classConfig.getCombat().getProjectileDamageReduction();
                    }
                }


                double damageClassModifer_attackBonnus = damageProyectilBonus - damageProyectilReduction;

                double bardBuff = 0;
                double mageDebuff = 0;

                if (FactionRepository.getInstance().isMemberInFaction(atacador)){
                    for (Player player: getNearbyPlayers(atacador,config.getRadioBardEffect())){
                        if ("bard".equalsIgnoreCase(
                                playerClassMemory.getMemberClassPlayer(player)
                                        .get().getClassId()
                        ) && FactionRepository.getInstance().isMembersEqualsFaction(player,atacador)){
                            Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                            Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                            BardItem bardItemMainHand = BardItem.fromMaterial(materialMainHand);
                            BardItem bardItemOffHand = BardItem.fromMaterial(materialOffHand);

                            if (bardItemMainHand != null) {
                                if (bardItemMainHand == BardItem.DamageProyectilBuff) {
                                    bardBuff += config.getBardConfig().getDamageProyectilBuff();
                                }
                            }
                            if (bardItemOffHand != null) {
                                if (bardItemOffHand == BardItem.DamageProyectilBuff){
                                    bardBuff += config.getBardConfig().getDamageProyectilBuff();
                                }
                            }
                            break;
                        }

                    }
                }
                for (Player player: getNearbyPlayers(atacador,config.getRadioMageEffect())){
                    if ("mage".equalsIgnoreCase(
                            playerClassMemory.getMemberClassPlayer(player)
                                    .get().getClassId()
                    )
                            && !FactionRepository.getInstance().isMembersEqualsFaction(player,atacador)){
                        Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                        Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                        MageItem mageItemMainHand = MageItem.fromMaterial(materialMainHand);
                        MageItem mageItemOffHand = MageItem.fromMaterial(materialOffHand);

                        if (mageItemMainHand != null) {
                            if (mageItemMainHand == MageItem.DamageProyectilDebuff) {
                                mageDebuff += config.getMageConfig().getDamageProyectilDebuff();
                            }
                        }
                        if (mageItemOffHand != null) {
                            if (mageItemOffHand == MageItem.DamageProyectilDebuff){
                                mageDebuff += config.getMageConfig().getDamageProyectilDebuff();
                            }
                        }
                        break;
                    }
                }
                double damageByBardAndMage = bardBuff-mageDebuff;



                //pociones custom, posicon de resitencia proyetil y damage proyectil
                ActiveCustomPotionEffect atacadorDamageEffect = ExcelentHcf.getCustomPotionEffectManager().getEffect
                        (atacador.getUniqueId(), new NamespacedKey(plugin,"damage_proyectil"));

                ActiveCustomPotionEffect defensorResistenceEffect = ExcelentHcf.getCustomPotionEffectManager().getEffect
                        (defensor.getUniqueId(), new NamespacedKey(plugin,"resistence_proyectil"));


                double damageAtacadorProyectil = 0;
                double resistenceDefensorProyectil = 0;

                if (atacadorDamageEffect != null) {
                    int amplifier = atacadorDamageEffect.getAmplifier();
                    int remainingTicks = atacadorDamageEffect.getRemainingTicks();

                    atacador.sendMessage("Nivel: " + (amplifier + 1));
                    atacador.sendMessage("Tiempo restante: " + remainingTicks / 20.0 + " segundos");

                    damageAtacadorProyectil = (amplifier + 1) * 0.2;
                }

                if (defensorResistenceEffect != null) {
                    int amplifier = atacadorDamageEffect.getAmplifier();
                    int remainingTicks = atacadorDamageEffect.getRemainingTicks();

                    defensor.sendMessage("Nivel: " + (amplifier + 1));
                    defensor.sendMessage("Tiempo restante: " + remainingTicks / 20.0 + " segundos");

                    resistenceDefensorProyectil= (amplifier + 1) * 0.2;
                }

                double damageEffectProyectil = damageAtacadorProyectil - resistenceDefensorProyectil;

                double atacador_enchant_damage = 0;
                double defensor_enchant_defensaPlana = 0;

                double defensor_enchant_defensaPorcentual = 0;

                Enchantment proyectilDamage = RegistryAccess.registryAccess()
                        .getRegistry(RegistryKey.ENCHANTMENT)
                        .get(ExcelentHcfBootstrap.PROYECTIL_DAMAGE_KEY);

                Enchantment proyectilDefensePlano = RegistryAccess.registryAccess()
                        .getRegistry(RegistryKey.ENCHANTMENT)
                        .get(ExcelentHcfBootstrap.PROYECTIL_DEFENSE_PLANO);

                Enchantment proyectilDefensePorcentual = RegistryAccess.registryAccess()
                        .getRegistry(RegistryKey.ENCHANTMENT)
                        .get(ExcelentHcfBootstrap.PROYECTIL_DEFENSE_PORCENTUAL);

                ItemStack item = atacador.getInventory().getItemInMainHand();
                int nivel = item.getEnchantmentLevel(proyectilDamage);

                if (nivel > 0) {
                    atacador_enchant_damage = nivel;
                }

                for (ItemStack armorPiece : defensor.getInventory().getArmorContents()) {
                    if (armorPiece == null || armorPiece.getType().isAir()) {
                        continue;
                    }
                    int levelPlano = armorPiece.getEnchantmentLevel(proyectilDefensePlano);
                    int levelPorcentual = armorPiece.getEnchantmentLevel(proyectilDefensePorcentual);

                    if (levelPlano > 0) {
                        defensor_enchant_defensaPlana += levelPlano;
                    }
                    if (levelPorcentual > 0) {
                        defensor_enchant_defensaPorcentual += levelPorcentual;
                    }
                }
                defensor_enchant_defensaPlana *= 0.2;

                if ("rogue".equalsIgnoreCase(
                        playerClassMemory.getMemberClassPlayer(defensor)
                                .get().getClassId())){
                    damageBase -= 1;
                    if ("archer".equalsIgnoreCase(
                            playerClassMemory.getMemberClassPlayer(atacador)
                                    .get().getClassId())){damageBase -= 2;damageClassModifer_attackBonnus -= 0.2; }
                }


                double damagePlanoAtacadorDefensorEnchant = atacador_enchant_damage - defensor_enchant_defensaPlana;

                SkillsUser atacadorAttributos = ExcelentHcf.getAuraSkillsApi().getUser(atacador.getUniqueId());
                double atacadorStat_danoProyectil = atacadorAttributos.getStatLevel(StatsManager.PROYECTIL_DAMAGE);


                bardBuff = 0;
                mageDebuff = 0;
                double diamondBuff = 0;

                Player diamondPlayer = null;
                if (FactionRepository.getInstance().isMemberInFaction(defensor)){
                    for (Player player: getNearbyPlayers(defensor,config.getRadioDiamondEffect())){
                        player.sendMessage("jugador");
                        if ("diamond".equalsIgnoreCase(
                                playerClassMemory.getMemberClassPlayer(player)
                                        .get().getClassId()) && FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                            player.sendMessage("XD");
                            diamondBuff = 0.2;

                            diamondPlayer = player;
                            break;
                        }

                    }
                }
                if (FactionRepository.getInstance().isMemberInFaction(defensor)){
                    for (Player player: getNearbyPlayers(defensor,config.getRadioBardEffect())){
                        if ("Bard".equalsIgnoreCase(
                                playerClassMemory.getMemberClassPlayer(player)
                                        .get().getClassId()
                        ) && FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                            Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                            Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                            BardItem bardItemMainHand = BardItem.fromMaterial(materialMainHand);
                            BardItem bardItemOffHand = BardItem.fromMaterial(materialOffHand);

                            if (bardItemMainHand != null) {
                                if (bardItemMainHand == BardItem.ResistenceProyectilBuff) {
                                    bardBuff += config.getBardConfig().getResistanceProyectilBuff();
                                }
                            }
                            if (bardItemOffHand != null) {
                                if (bardItemOffHand == BardItem.ResistenceProyectilBuff){
                                    bardBuff += config.getBardConfig().getResistanceProyectilBuff();
                                }
                            }
                            break;
                        }

                    }
                }
                for (Player player: getNearbyPlayers(defensor,config.getRadioMageEffect())){
                    if ("Mage".equalsIgnoreCase(
                            playerClassMemory.getMemberClassPlayer(player)
                                    .get().getClassId()
                    ) && !FactionRepository.getInstance().isMembersEqualsFaction(player,defensor)){
                        Material materialMainHand = player.getInventory().getItemInMainHand().getType();
                        Material materialOffHand = player.getInventory().getItemInOffHand().getType();

                        MageItem mageItemMainHand = MageItem.fromMaterial(materialMainHand);
                        MageItem mageItemOffHand = MageItem.fromMaterial(materialOffHand);

                        if (mageItemMainHand != null) {
                            if (mageItemMainHand == MageItem.VulnerabilityDebuff) {
                                mageDebuff += config.getMageConfig().getVulnerabilityProyectilDebuff();
                            }
                        }
                        if (mageItemOffHand != null) {
                            if (mageItemOffHand == MageItem.VulnerabilityDebuff){
                                mageDebuff += config.getMageConfig().getVulnerabilityProyectilDebuff();
                            }
                        }
                        break;
                    }
                }
                double defenseByBardAndMage = bardBuff-mageDebuff - diamondBuff;

                SkillsUser defensorAttributos = ExcelentHcf.getAuraSkillsApi().getUser(defensor.getUniqueId());
                double defensorStat_resistenciaProyectilPorcentual = defensorAttributos.getStatLevel(StatsManager.PROYECTIL_RESISTANCE_PORCENTUAL);
                double defensorStat_resistenciaProyectilPlano= defensorAttributos.getStatLevel(StatsManager.PROYECTIL_RESISTANCE_PLANO) * 0.1;

                double damageFinal = ((damageBase + atacadorStat_danoProyectil+ damagePlanoAtacadorDefensorEnchant - defensorStat_resistenciaProyectilPlano)
                        * (1 + (damageClassModifer_attackBonnus + damageByBardAndMage + damageEffectProyectil +defenseByBardAndMage)))
                        * ( 1 - ((0.03*defensorStat_resistenciaProyectilPorcentual + ( 0.01 * defensor_enchant_defensaPorcentual))));

                damageFinal = Math.round(damageFinal * 100.0) / 100.0;




                atacador.sendMessage("damageFinal" + damageFinal);
                atacador.sendMessage("damageGeneral" + damageBase);
                atacador.sendMessage("atacadorStat_danoProyectil" + atacadorStat_danoProyectil);
                atacador.sendMessage("damageClassModifer_attackBonnus" + damageClassModifer_attackBonnus);
                atacador.sendMessage("damagePlanoAtacadorDefensorEnchant" + damagePlanoAtacadorDefensorEnchant);
                atacador.sendMessage("defensorStat_resistenciaProyectilPlano" + defensorStat_resistenciaProyectilPlano);
                atacador.sendMessage("damageByBardAndMage" + damageByBardAndMage);
                atacador.sendMessage("damageEffectProyectil" + damageEffectProyectil);
                atacador.sendMessage("defenseByBardAndMage" + defenseByBardAndMage);
                atacador.sendMessage("defensor_enchant_defensaPorcentual" + defensor_enchant_defensaPorcentual);
                atacador.sendMessage("defensorStat_resistenciaFisicaPorcentual" +defensorStat_resistenciaProyectilPorcentual);


                if (damageFinal <= 0){ e.setCancelled(true); return;};

                if ("diamond".equalsIgnoreCase(
                        playerClassMemory.getMemberClassPlayer(defensor)
                                .get().getClassId())){
                    double projectedHealth = defensor.getHealth() - damageFinal;

                    if (projectedHealth > 0.0
                            && projectedHealth <= HEALTH_THRESHOLD) {

                        UUID playerId = defensor.getUniqueId();
                        long now = System.currentTimeMillis();

                        Long cooldownExpiry = cooldownsDiamond.get(playerId);

                        // Si el cooldown sigue activo, no ejecutar la habilidad.
                        if (cooldownExpiry == null || now >= cooldownExpiry) {

                            // Limpiar la entrada anterior si el cooldown expiró.
                            if (cooldownExpiry != null) {
                                cooldownsDiamond.remove(playerId);
                            }

                            // Registrar el nuevo cooldown.
                            cooldownsDiamond.put(playerId, now + COOLDOWN_MILLIS);

                            defensor.addPotionEffect(
                                    new PotionEffect(
                                            PotionEffectType.ABSORPTION,
                                            ABSORPTION_DURATION_TICKS,
                                            ABSORPTION_AMPLIFIER
                                    ),
                                    true
                            );
                        }
                    }
                }


                double absorption = defensor.getAbsorptionAmount();
                double damage = damageFinal;

                double absorbedDamage = Math.min(absorption, damage);
                defensor.setAbsorptionAmount(absorption - absorbedDamage);

                damage -= absorbedDamage;


                e.setDamage(EntityDamageEvent.DamageModifier.RESISTANCE, 0);
                e.setDamage(EntityDamageEvent.DamageModifier.ABSORPTION,0);
                e.setDamage(EntityDamageEvent.DamageModifier.INVULNERABILITY_REDUCTION,0);
                //e.setDamage(EntityDamageEvent.DamageModifier.HARD_HAT,0);
                e.setDamage(EntityDamageEvent.DamageModifier.ARMOR,0);

                e.setDamage(damage);



                if (diamondPlayer != null){
                    diamondPlayer.sendMessage("daño: " + (damageFinal * 0.2));
                    diamondPlayer.damage(damageFinal * 0.2);}
                //ta bien creo
                return;

            }
        }

    }
    public Collection<Player> getNearbyPlayers(Player player, double radius) {
        Location center = player.getLocation();
        double radiusSquared = radius * radius;

        return center.getNearbyPlayers(
                radius, radius, radius,
                other -> other != player
                        && other.getLocation().distanceSquared(center) <= radiusSquared
        );
    }
    private void damageGoldenSword(Player player, ItemStack weapon) {
        ItemMeta meta = weapon.getItemMeta();

        if (meta != null && meta.hasEnchant(Enchantment.UNBREAKING)) {
            int level = meta.getEnchantLevel(Enchantment.UNBREAKING);

            if (level > 1) {
                meta.removeEnchant(Enchantment.UNBREAKING);
                meta.addEnchant(Enchantment.UNBREAKING, level - 1, true);
                weapon.setItemMeta(meta);
            } else {
                meta.removeEnchant(Enchantment.UNBREAKING);
                weapon.setItemMeta(meta);
            }

            return;
        }

        player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
    }

    public boolean isOnCooldownRogue(Player player) {
        Long expiry = cooldownsRogue.get(player.getUniqueId());
        return expiry != null && System.currentTimeMillis() < expiry;
    }

    public long getRemainingCooldownMillisRogue(Player player) {
        Long expiry = cooldownsRogue.get(player.getUniqueId());

        if (expiry == null) {
            return 0L;
        }

        long remaining = expiry - System.currentTimeMillis();

        if (remaining <= 0L) {
            cooldownsRogue.remove(player.getUniqueId());
            return 0L;
        }

        return remaining;
    }

    public static boolean isOnCooldownDiamond(Player player) {
        Long expiry = cooldownsDiamond.get(player.getUniqueId());

        return expiry != null && System.currentTimeMillis() < expiry;
    }

    public static long getRemainingCooldownMillisDiamond(Player player) {
        Long expiry = cooldownsDiamond.get(player.getUniqueId());

        if (expiry == null) {
            return 0L;
        }

        return Math.max(0L, expiry - System.currentTimeMillis());
    }

}
