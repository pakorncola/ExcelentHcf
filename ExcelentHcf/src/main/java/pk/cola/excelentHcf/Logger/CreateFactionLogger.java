package pk.cola.excelentHcf.Logger;

import ca.xef5000.ultimateLogger.api.LogData;
import ca.xef5000.ultimateLogger.api.LogDefinition;
import ca.xef5000.ultimateLogger.api.ParameterDefinition;
import ca.xef5000.ultimateLogger.api.ParameterType;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import pk.cola.excelentHcf.ExcelentHcf;
import pk.cola.excelentHcf.Excepciones.Faction.ExceptionFaction;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.FactionEvents.FactionActionEvent;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;
import pk.cola.excelentHcf.Servicios.FactionValidationService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CreateFactionLogger extends LogDefinition<FactionActionEvent> {
    @Override
    public String getId() {
        return "player_createFaction";
    }

    @Override
    public Class<FactionActionEvent> getEventClass() {
        return FactionActionEvent.class;
    }

    @Override
    public boolean shouldLog(FactionActionEvent factionActionEvent) {
        Bukkit.getConsoleSender().sendMessage(factionActionEvent.getContext().actionType().toString());
        return factionActionEvent.getContext().actionType() == FactionActionType.CREATE_FACTION;
    }

    @Override
    public LogData captureData(FactionActionEvent factionActionEvent) {
        LogData data = new LogData();
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/mm"));

        data.put("playerName",factionActionEvent.getContext().actorName())
                .put("playerUUID",factionActionEvent.getContext().actorUUID())
                .put("factionName", factionActionEvent.getContext().factionName())
                .put("time", time);


        return data;
    }

    @Override
    public List<ParameterDefinition> getFilterableParameters() {
        return List.of(
                new ParameterDefinition("playerName","Player Name", ParameterType.STRING),
                new ParameterDefinition("playerUUID","Player UUID",ParameterType.UUID),
                new ParameterDefinition("factionName","Faction Name",ParameterType.STRING),
                new ParameterDefinition("time", "Y/M/D/H/m",ParameterType.STRING)
        );
    }
}
