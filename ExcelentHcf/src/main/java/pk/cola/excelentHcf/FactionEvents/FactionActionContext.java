package pk.cola.excelentHcf.FactionEvents;

import pk.cola.excelentHcf.FactionEvents.Types.FactionActionType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;

import java.util.Map;
import java.util.UUID;

public record FactionActionContext(

        FactionActionType actionType,

        FactionActorType actorType,

        UUID actorUUID,

        String actorName,

        UUID factionID,

        String factionName,

        UUID targetUUID,

        String targetName,

        String reason,

        Map<String, String> metadata

) {

    public FactionActionContext {
        metadata = metadata == null
                ? Map.of()
                : Map.copyOf(metadata);
    }
}
