package pk.cola.excelentHcf.Hooks;

import ca.xef5000.ultimateLogger.UltimateLogger;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import pk.cola.excelentHcf.Logger.*;

import static org.bukkit.Bukkit.getLogger;
import static org.bukkit.Bukkit.getServer;

public class UltimateLoggerHook {
    private static UltimateLogger ultimateLogger = null;

    private UltimateLoggerHook(){}

    private static void setupLogger(){
        UltimateLogger up = (UltimateLogger) getServer().getPluginManager().getPlugin("UltimateLogger");
        if (up != null){
            ultimateLogger = up;
        }
    }

    private static boolean hasUltimateLogger(){
        return ultimateLogger != null;
    }

    public static void loadCustomRegistry(){
        if (!hasUltimateLogger())
            throw new UnsupportedOperationException("UltimateLogger economy has no found, call has UltimateLogger(), chekea eso");

        ultimateLogger.getLogManager().registerLogDefinition(new AlmasLoggerForKillPlayer());
        ultimateLogger.getLogManager().registerLogDefinition(new CreateFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new JoinFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new DisbandFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new LeaveFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new kickFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new ForceDisbandFaction());
        ultimateLogger.getLogManager().registerLogDefinition(new DepositFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new WithDrawFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new PromoteFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new DemoteFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new SetLeaderFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new CreateRegionFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new SetHomeFactionLogger());
        ultimateLogger.getLogManager().registerLogDefinition(new HomeFactionLogger());
    }

    static {
        if (Bukkit.getPluginManager().getPlugin("UltimateLogger") != null){
            setupLogger();
        }
    }


}
