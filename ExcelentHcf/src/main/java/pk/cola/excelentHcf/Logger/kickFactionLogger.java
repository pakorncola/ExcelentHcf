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

public class kickFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "player_kickFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.KICK_MEMBER;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));

        data.put("playerKickerName",factionActionEvent.getContext().actorName())
                .put("playerKickerUUID",factionActionEvent.getContext().actorUUID())
                .put("playerKickName",factionActionEvent.getContext().targetName())
                .put("playerKickUUID",factionActionEvent.getContext().targetUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerKickerName","Player Kicker Name", ParameterType.STRING),
                new ParameterDefinition("playerKickerUUID","Player Kicker UUID",ParameterType.UUID),
                new ParameterDefinition("playerKickName","Player Kick Name", ParameterType.STRING),
                new ParameterDefinition("playerKickUUID","Player Kick UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
