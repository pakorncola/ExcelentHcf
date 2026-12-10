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

public class SetLeaderFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "setLeaderFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.SET_LEADER;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));

        data.put("playerOldLeaderName",factionActionEvent.getContext().actorName())
                .put("playerOldLeaderUUID",factionActionEvent.getContext().actorUUID())
                .put("playerNewLeaderName",factionActionEvent.getContext().targetName())
                .put("playerNewLeaderUUID",factionActionEvent.getContext().targetUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerOldLeaderName","Player Old Leader Name", ParameterType.STRING),
                new ParameterDefinition("playerOldLeaderUUID","Player Old Leader UUID",ParameterType.UUID),
                new ParameterDefinition("playerNewLeaderName","Player New Leader Name", ParameterType.STRING),
                new ParameterDefinition("playerNewLeaderUUID","Player New Leader UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
