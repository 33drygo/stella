package dev.drygo.stella.api;

import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.manager.TeamManager;

import java.util.List;
import java.util.UUID;

/**
 * Public entry point for other plugins. Thin static wrapper over the internal managers;
 * the actual logic (events, hooks, persistence) lives in TeamManager.
 *
 * Mutating methods fire Bukkit events and must be called from the main thread;
 * the player-team events are cancellable.
 */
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

    /** Highest-priority team the player belongs to, or null. */
    public static Team getMainTeam(UUID player) {
        return TeamManager.getTeamOf(player);
    }

    /** Every team the player belongs to, highest priority first. */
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

    /** Resolves a name to a uuid (online, cached, or known offline), or null. */
    public static UUID resolvePlayer(String name) {
        return NameCache.resolveUuid(name);
    }

    /** Last known name for a uuid, or null. */
    public static String getPlayerName(UUID player) {
        return NameCache.getName(player);
    }

    // ── Team mutations ──────────────────────────────────────────────────────

    /** @return the created team, or null if the id is invalid or already in use. */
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

    /** @return true if added; false if the team/player is invalid, already a member, or the event was cancelled. */
    public static boolean addMember(String teamId, UUID player) {
        return TeamManager.addMember(teamId, player);
    }

    /** @return true if removed; false if the team/player is invalid, not a member, or the event was cancelled. */
    public static boolean removeMember(String teamId, UUID player) {
        return TeamManager.removeMember(teamId, player);
    }
}
