package pk.cola.excelentHcf.FactionEvents;

import pk.cola.excelentHcf.FactionEvents.Types.FactionActorType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionChangeType;
import pk.cola.excelentHcf.FactionEvents.Types.FactionMemoryType;

import java.util.UUID;

public record FactionMemoryChangeContext(

        FactionMemoryType memoryType,

        FactionChangeType changeType,

        FactionActorType actorType,

        UUID actorUUID,

        String actorName,

        UUID factionID,

        String factionName,

        UUID entityID,

        String field,

        String oldValue,

        String newValue

) {
}