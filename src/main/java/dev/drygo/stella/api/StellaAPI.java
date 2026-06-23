package dev.drygo.stella.api;

import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TeamManager;

import java.util.List;
import java.util.UUID;

// Mutating methods fire TeamEvents and must run on the server thread.
public final class StellaAPI {

    private StellaAPI() {}

    // ── Team queries ────────────────────────────────────────────────────────

    public static Team getTeam(String id) {
        return TeamManager.getTeam(id);
    }

    public static boolean teamExists(String id) {
        return TeamManager.exists(id);
    }

    public static List<Team> getTeams() {
        return TeamManager.getTeams();
    }

    public static List<String> getTeamIds() {
        return TeamManager.getTeamIds();
    }

    // ── Player queries ──────────────────────────────────────────────────────

    public static Team getMainTeam(UUID player) {
        return TeamManager.getTeamOf(player);
    }

    // Highest priority first.
    public static List<Team> getPlayerTeams(UUID player) {
        return TeamManager.getTeamsOf(player);
    }

    public static boolean isInTeam(UUID player, String teamId) {
        Team team = TeamManager.getTeam(teamId);
        return team != null && team.getMembers().contains(player);
    }

    public static boolean isInAnyTeam(UUID player) {
        return TeamManager.getTeamOf(player) != null;
    }

    public static UUID resolvePlayer(String name) {
        return NameCache.resolveUuid(name);
    }

    public static String getPlayerName(UUID player) {
        return NameCache.getName(player);
    }

    // ── Team mutations ──────────────────────────────────────────────────────

    public static Team createTeam(String id, int priority) {
        return TeamManager.createTeam(id, priority);
    }

    public static boolean deleteTeam(String id) {
        return TeamManager.deleteTeam(id);
    }

    public static boolean setColor(String teamId, String color) {
        return TeamManager.setColor(teamId, color);
    }

    public static boolean setDisplayName(String teamId, String displayName) {
        return TeamManager.setDisplayName(teamId, displayName);
    }

    public static boolean setPriority(String teamId, int priority) {
        return TeamManager.setPriority(teamId, priority);
    }

    // ── Membership mutations ────────────────────────────────────────────────

    public static boolean addMember(String teamId, UUID player) {
        return TeamManager.addMember(teamId, player);
    }

    public static boolean removeMember(String teamId, UUID player) {
        return TeamManager.removeMember(teamId, player);
    }
}
