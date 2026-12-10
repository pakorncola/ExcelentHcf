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

public class HomeFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "homeFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.HOME;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));
        String[] points = factionActionEvent.getContext().reason().split("/", 2);

        data.put("playerName",factionActionEvent.getContext().actorName())
                .put("playerUUID",factionActionEvent.getContext().actorUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("oldPosition", points[0])
                .put("newPosition", points[1])
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerName","Player Name", ParameterType.STRING),
                new ParameterDefinition("playerUUID","Player UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("oldPosition","Antigua Posicion",ParameterType.STRING),
                new ParameterDefinition("newPosition","Nuevo Posicion",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
