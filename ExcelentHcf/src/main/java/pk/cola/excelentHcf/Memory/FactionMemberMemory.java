package pk.cola.excelentHcf.Memory;

import org.bukkit.OfflinePlayer;
import pk.cola.excelentHcf.Faction.F.FactionMember;

import java.util.*;


public class FactionMemberMemory {
    private final HashMap<UUID, FactionMember> memberBy_UUID = new HashMap<>();
    private final HashMap<UUID, FactionMember> memberBy_PlayerID = new HashMap<>();
    private  final HashMap<UUID, ArrayList<FactionMember>> membersBy_FactionUUID = new HashMap<>();


    private static final FactionMemberMemory member = new FactionMemberMemory();

    public static FactionMemberMemory getInstance(){
        return  member;
    }

    public Optional<FactionMember> getMemberId(UUID uuid) {
        return Optional.ofNullable(memberBy_UUID.get(uuid));
    }
    public Optional<FactionMember> getMemberPlayer(OfflinePlayer player) {
        return Optional.ofNullable(memberBy_PlayerID.get(player.getUniqueId()));
    }


    public void addMember(FactionMember member) {
       // memberSet.add(member);
        memberBy_UUID.put(member.getFactionMemberID(),member);
        memberBy_PlayerID.put(member.getPlayerID(),member);

        membersBy_FactionUUID
                .computeIfAbsent(member.getFactionID(), k -> new ArrayList<>())
                .add(member);
    }

    public void removeMember(FactionMember member) {

        memberBy_UUID.remove(member.getFactionMemberID());
        memberBy_PlayerID.remove(member.getPlayerID());

        ArrayList<FactionMember> members =
                membersBy_FactionUUID.get(member.getFactionID());

        if (members != null) {
            members.remove(member);

            /*if (members.isEmpty()) {
                membersBy_FactionUUID.remove(member.getFactionID());
            }*/
        }
    }
    public ArrayList<FactionMember> getMembersByFactionId(UUID factionId) {
        return membersBy_FactionUUID.get(factionId);
    }
    public void removeMembersByFactionId(UUID factionId) {

        ArrayList<FactionMember> members =
                membersBy_FactionUUID.remove(factionId);

        if (members == null) {
            return;
        }

        for (FactionMember member : members) {

            memberBy_UUID.remove(member.getFactionMemberID());

            memberBy_PlayerID.remove(member.getPlayerID());
        }
    }

    /*public boolean containMember(FactionMember member) {
        return memberSet.contains(member);
    }*/
}
