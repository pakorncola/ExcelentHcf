package pk.cola.excelentHcf.Faction;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.time.Instant;
import java.util.*;

public final class InvitationManager {
    /*
     * Jugador invitado
     *      ↓
     * Faction ID
     *      ↓
     * Invitation
     */
    private static final Map<UUID, Map<UUID, FactionInvitation>> invitationsByPlayer = new HashMap<>();

    private static final InvitationManager instance = new InvitationManager();
    private InvitationManager(){

    }
    public static InvitationManager getInstance(){
        return instance;
    }
    public void create(FactionInvitation invitation) {

        invitationsByPlayer
                .computeIfAbsent(
                        invitation.getInvitedId(),
                        ignored -> new HashMap<>()
                )
                .put(
                        invitation.getFactionId(),
                        invitation
                );
    }

    public Optional<FactionInvitation> get(
            UUID playerId,
            UUID factionId
    ) {

        Map<UUID, FactionInvitation> invitations =
                invitationsByPlayer.get(playerId);

        if (invitations == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                invitations.get(factionId)
        );
    }

    public Optional<FactionInvitation> remove(
            UUID playerId,
            UUID factionId
    ) {

        Map<UUID, FactionInvitation> invitations =
                invitationsByPlayer.get(playerId);

        if (invitations == null) {
            return Optional.empty();
        }

        FactionInvitation removed =
                invitations.remove(factionId);

        if (invitations.isEmpty()) {
            invitationsByPlayer.remove(playerId);
        }

        return Optional.ofNullable(removed);
    }

    public boolean exists(
            UUID playerId,
            UUID factionId
    ) {

        Map<UUID, FactionInvitation> invitations =
                invitationsByPlayer.get(playerId);

        return invitations != null
                && invitations.containsKey(factionId);
    }

    public Collection<FactionInvitation> getForPlayer(UUID playerId) {

        Map<UUID, FactionInvitation> invitations =
                invitationsByPlayer.get(playerId);

        if (invitations == null) {
            return List.of();
        }

        return List.copyOf(invitations.values());
    }

    public void removeExpired(Instant now) {

        Iterator<Map.Entry<UUID, Map<UUID, FactionInvitation>>> iterator =
                invitationsByPlayer.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<UUID, Map<UUID, FactionInvitation>> entry =
                    iterator.next();

            UUID playerId = entry.getKey();

            Map<UUID, FactionInvitation> invitations =
                    entry.getValue();

            Iterator<FactionInvitation> invitationIterator =
                    invitations.values().iterator();

            while (invitationIterator.hasNext()) {

                FactionInvitation invitation =
                        invitationIterator.next();

                if (!invitation.isExpired(now)) {
                    continue;
                }

                // Avisar antes de eliminar
                Player player = Bukkit.getPlayer(playerId);

                if (player != null) {

                    FactionMemory.getInstance()
                            .getFactionbyId(invitation.getFactionId())
                            .ifPresent(faction -> {

                                player.sendMessage(
                                        "§cLa invitación de la faction §e"
                                                + faction.getNombreGUI()
                                                + " §cha expirado."
                                );
                            });
                }

                invitationIterator.remove();
            }

            if (invitations.isEmpty()) {
                iterator.remove();
            }
        }
    }
    public static Collection<Faction> getPendingInvites(UUID playerId) {

        Map<UUID, FactionInvitation> invitations =
                invitationsByPlayer.get(playerId);

        if (invitations == null) {
            return List.of();
        }

        return invitations.values()
                .stream()
                .map(invitation ->
                        FactionMemory.getInstance()
                                .getFactionbyId(invitation.getFactionId())
                )
                .flatMap(Optional::stream)
                .toList();
    }

    public void clear() {
        invitationsByPlayer.clear();
    }
}
