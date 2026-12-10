package pk.cola.excelentHcf.Logger;

import ca.xef5000.ultimateLogger.api.LogData;
import ca.xef5000.ultimateLogger.api.LogDefinition;
import ca.xef5000.ultimateLogger.api.ParameterDefinition;
import ca.xef5000.ultimateLogger.api.ParameterType;
import org.bukkit.Bukkit;
import pk.cola.excelentHcf.FactionEvents.FactionActionEvent;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DemoteFactionLogger  extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "demoteFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.DEMOTE_MEMBER;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));
        String[] parts = factionActionEvent.getContext().reason().split("/");

        data.put("playerToDemoteName",factionActionEvent.getContext().actorName())
                .put("playerToDemoteUUID",factionActionEvent.getContext().actorUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("playerNameDemote",factionActionEvent.getContext().targetName())
                .put("playerUUIDDemote",factionActionEvent.getContext().targetUUID())
                .put("RolAfter",parts[0])
                .put("RolBefore",parts[1])
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerToDemoteName","Player To Demote Name", ParameterType.STRING),
                new ParameterDefinition("playerToDemoteUUID","Player To Demote UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("playerNameDemote","Player Demote Name", ParameterType.STRING),
                new ParameterDefinition("playerUUIDDemote","Player Promote UUID",ParameterType.UUID),
                new ParameterDefinition("RolAfter","Player Demote Rol After", ParameterType.STRING),
                new ParameterDefinition("RolBefore","Player Demote Rol Before",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
