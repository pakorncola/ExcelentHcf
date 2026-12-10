package pk.cola.excelentHcf.Faction.Team;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import pk.cola.excelentHcf.Faction.F.Faction;
import pk.cola.excelentHcf.Faction.F.FactionMember;
import pk.cola.excelentHcf.Memory.FactionMemberMemory;
import pk.cola.excelentHcf.Memory.FactionMemory;

import java.util.Set;
import java.util.UUID;

public class FactionTeam {
    private static final Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
    private static final String sinFaction = "N";
    public static Scoreboard getMainScoreBoard() {
        return main;
    }
    public static String getSinFaction() {
        return "N";
    }
    public static Team getTeamByFactionName(String factionName){
        return main.getTeam(factionName);
    }
    public static void createTeam(String factionName){
        Team team = main.registerNewTeam(factionName);
        applyDefaults(team);
    }


    public static void addMember(String factionName, String playerName) {
        Team team = getTeamByFactionName(factionName);
        team.addEntry(playerName);


    }

    public static void removeMember(String factionName, String playerName) {
        Team team = getTeamByFactionName(factionName);
        team.removeEntry(playerName);

    }

    public static void deleteFaction(Faction faction) {

        Team team = main.getTeam(faction.getNombreGUI());
        Team teamBase = main.getTeam(sinFaction);

        if (team == null) {
            return;
        }

        for (FactionMember factionMember :
                FactionMemberMemory.getInstance()
                        .getMembersByFactionId(faction.getId())) {

            OfflinePlayer player =
                    Bukkit.getOfflinePlayer(factionMember.getPlayerID());

            String playerName = player.getName();

            if (playerName == null) {
                continue;
            }

            team.removeEntry(playerName);

            if (teamBase != null) {
                teamBase.addEntry(playerName);
            }
        }

        team.unregister();
    }

    private static void applyDefaults(Team team) {
        team.setAllowFriendlyFire(false);
        team.setCanSeeFriendlyInvisibles(true);
        team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.FOR_OTHER_TEAMS);
    }
}
