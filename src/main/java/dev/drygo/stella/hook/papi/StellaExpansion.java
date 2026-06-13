package dev.drygo.stella.hook.papi;

import dev.drygo.stella.Stella;
import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.manager.TeamManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.UUID;

public class StellaExpansion extends PlaceholderExpansion {

    @Override
    public String getIdentifier() {
        return "stella";
    }

    @Override
    public String getAuthor() {
        return String.join(", ", Stella.getInstance().getDescription().getAuthors());
    }

    @Override
    public String getVersion() {
        return Stella.getInstance().getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {

        switch (params) {
            case "total_teams": {
                return String.valueOf(TeamManager.getTeams().size());
            }
            case "total_players": {
                return String.valueOf(TeamManager.getAllPlayersInTeams().size());
            }
            case "all_teams": {
                return String.join(", ", TeamManager.getTeamIds());
            }
            default: break;
        }

        if (params.startsWith("exists_")) {
            return bool(TeamManager.exists(arg(params, "exists_")));
        }
        if (params.startsWith("display_")) {
            return teamField(arg(params, "display_"), Team::getDisplayName);
        }
        if (params.startsWith("priority_")) {
            return teamField(arg(params, "priority_"), t -> String.valueOf(t.getPriority()));
        }
        if (params.startsWith("color_")) {
            return teamField(arg(params, "color_"), Team::getColor);
        }
        if (params.startsWith("size_")) {
            return teamField(arg(params, "size_"), t -> String.valueOf(t.getMembers().size()));
        }

        if (params.startsWith("player_team_display_")) {
            return mainTeamField(arg(params, "player_team_display_"), Team::getDisplayName);
        }
        if (params.startsWith("player_team_count_")) {
            return playerTeamCount(arg(params, "player_team_count_"));
        }
        if (params.startsWith("player_in_any_team_")) {
            return playerInAnyTeam(arg(params, "player_in_any_team_"));
        }
        if (params.startsWith("player_in_team_")) {
            return playerInNamedTeam(arg(params, "player_in_team_"));
        }
        if (params.startsWith("player_team_")) {
            return mainTeamField(arg(params, "player_team_"), Team::getId);
        }

        if (player == null) return "null";
        UUID self = player.getUniqueId();

        switch (params) {
            case "team": {
                return mainTeamField(self, Team::getId);
            }
            case "team_display": {
                return mainTeamField(self, Team::getDisplayName);
            }
            case "team_priority": {
                return mainTeamField(self, t -> String.valueOf(t.getPriority()));
            }
            case "team_color": {
                return mainTeamField(self, Team::getColor);
            }
            case "in_any_team": {
                return bool(TeamManager.getTeamOf(self) != null);
            }
            case "team_count": {
                return String.valueOf(TeamManager.getTeamsOf(self).size());
            }
            case "teams_list": {
                return teamsList(self);
            }
            default: break;
        }

        if (params.startsWith("in_team_")) {
            Team team = TeamManager.getTeam(arg(params, "in_team_"));
            return bool(team != null && team.getMembers().contains(self));
        }

        return null;
    }

    private interface Field {
        String of(Team team);
    }

    private static String arg(String params, String prefix) {
        return params.substring(prefix.length());
    }

    private static String teamField(String teamId, Field field) {
        Team team = TeamManager.getTeam(teamId);
        return team != null ? field.of(team) : "null";
    }

    private static String mainTeamField(String playerName, Field field) {
        UUID uuid = NameCache.resolveUuid(playerName);
        return uuid != null ? mainTeamField(uuid, field) : "null";
    }

    private static String mainTeamField(UUID uuid, Field field) {
        Team main = TeamManager.getTeamOf(uuid);
        return main != null ? field.of(main) : "null";
    }

    private static String playerTeamCount(String playerName) {
        UUID uuid = NameCache.resolveUuid(playerName);
        return uuid != null ? String.valueOf(TeamManager.getTeamsOf(uuid).size()) : "null";
    }

    private static String playerInAnyTeam(String playerName) {
        UUID uuid = NameCache.resolveUuid(playerName);
        return uuid != null ? bool(TeamManager.getTeamOf(uuid) != null) : "null";
    }

    private static String playerInNamedTeam(String rest) {
        String[] parts = rest.split(":", 2);
        if (parts.length != 2) return "null";
        UUID uuid = NameCache.resolveUuid(parts[0]);
        Team team = TeamManager.getTeam(parts[1]);
        if (uuid == null || team == null) return "null";
        return bool(team.getMembers().contains(uuid));
    }

    private static String teamsList(UUID uuid) {
        List<Team> teams = TeamManager.getTeamsOf(uuid);
        if (teams.isEmpty()) return "none";
        StringBuilder sb = new StringBuilder();
        for (Team team : teams) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(team.getId());
        }
        return sb.toString();
    }

    private static String bool(boolean value) {
        return value ? "true" : "false";
    }
}
