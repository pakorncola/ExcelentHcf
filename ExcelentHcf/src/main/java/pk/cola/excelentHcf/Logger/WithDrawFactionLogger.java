package pk.cola.excelentHcf.Logger;

import ca.xef5000.ultimateLogger.api.LogData;
import ca.xef5000.ultimateLogger.api.LogDefinition;
import ca.xef5000.ultimateLogger.api.ParameterDefinition;
import ca.xef5000.ultimateLogger.api.ParameterType;
import org.bukkit.Bukkit;
import pk.cola.excelentHcf.FactionEvents.FactionActionEvent;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.Hooks.VaultHook;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WithDrawFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "withDrawFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.WITHDRAW_FACTION;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));

        data.put("playerName",factionActionEvent.getContext().actorName())
                .put("playerUUID",factionActionEvent.getContext().actorUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("moneyDeposit",factionActionEvent.getContext().targetName())
                .put("moneyBeforeDeposit", FactionMemory.getInstance().getFactionbyId(factionActionEvent.getContext().factionID()).get().getMoneyFaction() + Double.parseDouble(factionActionEvent.getContext().targetName()))
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerName","Player Name", ParameterType.STRING),
                new ParameterDefinition("playerUUID","Player UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("moneyDeposit","Dinero Depositado",ParameterType.DOUBLE),
                new ParameterDefinition("moneyBeforeDeposit","Dinero Total Antes de Retiro",ParameterType.DOUBLE),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
