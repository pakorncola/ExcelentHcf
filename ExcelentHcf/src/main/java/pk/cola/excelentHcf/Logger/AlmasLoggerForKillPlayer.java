package pk.cola.excelentHcf.Logger;

import ca.xef5000.ultimateLogger.api.LogData;
import ca.xef5000.ultimateLogger.api.LogDefinition;
import ca.xef5000.ultimateLogger.api.ParameterDefinition;
import ca.xef5000.ultimateLogger.api.ParameterType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.List;

public class AlmasLoggerForKillPlayer extends LogDefinition<PlayerDeathEvent> {
    //aca se deberia guardar datos temporales, como las almas anteriores antes de la kill


    @Override
    public String getId() {
        return "getSoulsBy_PlayerKill";
    }

    @Override
    public Class<PlayerDeathEvent> getEventClass() {
        return PlayerDeathEvent.class;
    }


    //al hacer el custom de tipos de daño ver este problema:
    @Override
    public boolean shouldLog(PlayerDeathEvent e) {
        EntityDamageEvent lastDamage = e.getPlayer().getLastDamageCause();

        if (lastDamage != null){
           if (lastDamage instanceof EntityDamageByEntityEvent ee){
               return ee.getDamager() instanceof Player;
           }
        }



        return false;
    }

    @Override
    public LogData captureData(PlayerDeathEvent e) {
        Player pDeath = e.getPlayer();

        EntityDamageByEntityEvent ee = (EntityDamageByEntityEvent) pDeath.getLastDamageCause();
        Player killer = (Player) ee.getDamager();

        //aca deberia obtener de la base de datos la racha del jugador y las almas que optivo
        LogData data = new LogData()
                .put("killerSouls_name",killer.getName())
                .put("killerSouls_uuid",killer.getUniqueId().toString())
                .put("DeathSouls_name",pDeath.getName())
                .put("DeathSouls.uuid",pDeath.getUniqueId().toString())
                //aca deberia guardar las almas que obtuvo al matar, almas anteriores de la kill y almas posterioes a la kill la aracha del killer

                ;




        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("killerSouls_name","killerSouls Name", ParameterType.STRING),
                new ParameterDefinition("killerSouls_uuid", "KillerSouls UUID",ParameterType.UUID),
                new ParameterDefinition("deathSouls_name","DeathSouls Name",ParameterType.STRING),
                new ParameterDefinition("deathSouls.uuid", "DeathSouls Name",ParameterType.UUID)
                //buscar por otros parametros tambien
        );
    }
}
