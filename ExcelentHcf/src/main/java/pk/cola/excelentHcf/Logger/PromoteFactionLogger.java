package pk.cola.excelentHcf.Logger;

import ca.xef5000.ultimateLogger.api.LogData;
import ca.xef5000.ultimateLogger.api.LogDefinition;
import ca.xef5000.ultimateLogger.api.ParameterDefinition;
import ca.xef5000.ultimateLogger.api.ParameterType;
import org.bukkit.Bukkit;
import pk.cola.excelentHcf.FactionEvents.FactionActionEvent;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PromoteFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "promoteFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.PROMOTE_MEMBER;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));
        String[] parts = factionActionEvent.getContext().reason().split("/");

        data.put("playerToPromoteName",factionActionEvent.getContext().actorName())
                .put("playerToPromoteUUID",factionActionEvent.getContext().actorUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("playerNamePromote",factionActionEvent.getContext().targetName())
                .put("playerUUIDPromote",factionActionEvent.getContext().targetUUID())
                .put("RolAfter",parts[0])
                .put("RolBefore",parts[1])
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerToPromoteName","Player To Promote Name", ParameterType.STRING),
                new ParameterDefinition("playerToPromoteUUID","Player To Promote UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("playerNamePromote","Player Promote Name", ParameterType.STRING),
                new ParameterDefinition("playerUUIDPromote","Player Promote UUID",ParameterType.UUID),
                new ParameterDefinition("RolAfter","Player Promote Rol After", ParameterType.STRING),
                new ParameterDefinition("RolBefore","Player Promote Rol Before",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
