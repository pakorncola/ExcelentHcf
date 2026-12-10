package pk.cola.excelentHcf.Hooks;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;


public class VaultHook {
    private static Economy economy = null;

    private VaultHook(){}

    private static void setupEconomy(){
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp != null){
            economy = rsp.getProvider();
        }
    }

    public static boolean hasEconomy(){
        return economy != null;
    }

    public static void removeBank(String name){
        if (!hasEconomy())
            throw new UnsupportedOperationException("Vault economy has no found, call has economy(), chekea eso");

        economy.deleteBank(name);
    }



    public static double getBalanced(OfflinePlayer target){
        if (!hasEconomy())
            throw new UnsupportedOperationException("Vault economy has no found, call has economy(), chekea eso");
        return economy.getBalance(target);
    }
    public static String withDrawPlayer(OfflinePlayer target, double amount){
        if (!hasEconomy())
            throw new UnsupportedOperationException("Vault economy has no found, call has economy(), chekea eso");
        return economy.withdrawPlayer(target,amount).errorMessage;
    }


    public static String depositPlayer(OfflinePlayer target, double amount){
        if (!hasEconomy())
            throw new UnsupportedOperationException("Vault economy has no found, call has economy(), chekea eso");
        return economy.depositPlayer(target,amount).errorMessage;
    }
    public static String formatCurrencySymbol(double amount){
        if (!hasEconomy())
            throw new UnsupportedOperationException("Vault economy has no found, call has economy(), chekea eso");
        return amount + " " + ((((int) amount) == 1) ? economy.currencyNameSingular() : economy.currencyNamePlural());
    }

    public static void register(){
        if (Bukkit.getPluginManager().getPlugin("Vault") != null){
            setupEconomy();
        }
        Bukkit.getLogger().info("=== ECONOMY DEBUG ===");
        Bukkit.getLogger().info("Economy: " + economy.getName());
        Bukkit.getLogger().info("Class: " + economy.getClass().getName());
        Bukkit.getLogger().info("Bank support: " + economy.hasBankSupport());
        Bukkit.getLogger().info("Banks: " + economy.getBanks());
    }

}
