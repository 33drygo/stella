package dev.drygo.stella.team;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.drygo.stella.Stella;
import dev.drygo.stella.api.event.TeamEvents;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.hook.HookManager;
import net.minecraft.util.ActionResult;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TeamManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type DATA_TYPE = new TypeToken<Map<String, TeamData>>() {}.getType();

    private static final Map<String, Team> teams = new LinkedHashMap<>();
    private static Path file;

    private TeamManager() {}

    // Gson serialization shape for a single team.
    private static final class TeamData {
        int priority;
        String displayName;
        String color;
        List<String> members;
    }

    public static void init(Path dataDir) {
        file = dataDir.resolve("teams.json");
        load();
    }

    public static void reload() {
        load();
    }

    public static void shutdown() {
        save();
    }

    private static String defaultColor() {
        return ConfigManager.get().teams.defaultColor;
    }

    private static int defaultPriority() {
        return ConfigManager.get().teams.defaultPriority;
    }

    // ── queries ───────────────────────────────────────────────────────────────

    public static Team getTeam(String id) {
        if (id == null) return null;
        return teams.get(id.toLowerCase(Locale.ROOT));
    }

    public static boolean exists(String id) {
        return getTeam(id) != null;
    }

    public static List<String> getTeamIds() {
        return new ArrayList<>(teams.keySet());
    }

    public static List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    public static Set<UUID> getAllPlayersInTeams() {
        Set<UUID> all = new HashSet<>();
        for (Team team : teams.values()) all.addAll(team.getMembers());
        return all;
    }

    public static Team getTeamOf(UUID player) {
        if (player == null) return null;
        Team best = null;
        for (Team team : teams.values()) {
            if (!team.getMembers().contains(player)) continue;
            if (best == null || team.getPriority() > best.getPriority()) best = team;
        }
        return best;
    }

    public static List<Team> getTeamsOf(UUID player) {
        List<Team> out = new ArrayList<>();
        if (player == null) return out;
        for (Team team : teams.values()) {
            if (team.getMembers().contains(player)) out.add(team);
        }
        out.sort((a, b) -> Integer.compare(b.getPriority(), a.getPriority()));
        return out;
    }

    // ── team mutations ──────────────────────────────────────────────────────

    public static Team createTeam(String id) {
        return createTeam(id, defaultPriority());
    }

    public static Team createTeam(String id, int priority) {
        if (id == null || id.isBlank()) return null;
        String key = id.toLowerCase(Locale.ROOT);
        if (!key.matches("[a-z0-9_-]+")) return null;
        if (teams.containsKey(key)) return null;

        Team team = new Team(key, priority, new LinkedHashSet<>(), key, defaultColor());
        teams.put(key, team);
        save();
        TeamEvents.TEAM_CREATED.invoker().onCreate(team);
        return team;
    }

    public static boolean deleteTeam(String id) {
        if (id == null) return false;
        Team team = teams.remove(id.toLowerCase(Locale.ROOT));
        if (team == null) return false;

        save();
        TeamEvents.TEAM_DELETED.invoker().onDelete(team);
        HookManager.membershipChanged(new ArrayList<>(team.getMembers()));
        return true;
    }

    public static boolean setColor(String teamId, String color) {
        Team team = getTeam(teamId);
        if (team == null) return false;
        team.setColor(color);
        save();
        HookManager.teamChanged(team);
        return true;
    }

    public static boolean setDisplayName(String teamId, String displayName) {
        Team team = getTeam(teamId);
        if (team == null) return false;
        team.setDisplayName(displayName);
        save();
        HookManager.teamChanged(team);
        return true;
    }

    public static boolean setPriority(String teamId, int priority) {
        Team team = getTeam(teamId);
        if (team == null) return false;
        team.setPriority(priority);
        save();
        HookManager.teamChanged(team);
        HookManager.membershipChanged(new ArrayList<>(team.getMembers()));
        return true;
    }

    // ── membership mutations ────────────────────────────────────────────────

    public static boolean addMember(String teamId, UUID player) {
        Team team = getTeam(teamId);
        if (!canAdd(team, player)) return false;
        if (TeamEvents.PLAYER_JOIN_TEAM.invoker().onJoin(player, team) == ActionResult.FAIL) return false;

        team.addMember(player);
        save();
        HookManager.membershipChanged(player);
        return true;
    }

    public static boolean removeMember(String teamId, UUID player) {
        Team team = getTeam(teamId);
        if (!canRemove(team, player)) return false;
        if (TeamEvents.PLAYER_LEAVE_TEAM.invoker().onLeave(player, team) == ActionResult.FAIL) return false;

        team.removeMember(player);
        save();
        HookManager.membershipChanged(player);
        return true;
    }

    // Saves once for the whole batch.
    public static List<UUID> addMembers(String teamId, Iterable<UUID> players) {
        Team team = getTeam(teamId);
        List<UUID> changed = new ArrayList<>();
        if (team == null) return changed;
        for (UUID player : players) {
            if (!canAdd(team, player)) continue;
            if (TeamEvents.PLAYER_JOIN_TEAM.invoker().onJoin(player, team) == ActionResult.FAIL) continue;
            team.addMember(player);
            changed.add(player);
        }
        if (!changed.isEmpty()) {
            save();
            HookManager.membershipChanged(changed);
        }
        return changed;
    }

    // Saves once for the whole batch.
    public static List<UUID> removeMembers(String teamId, Iterable<UUID> players) {
        Team team = getTeam(teamId);
        List<UUID> changed = new ArrayList<>();
        if (team == null) return changed;
        for (UUID player : players) {
            if (!canRemove(team, player)) continue;
            if (TeamEvents.PLAYER_LEAVE_TEAM.invoker().onLeave(player, team) == ActionResult.FAIL) continue;
            team.removeMember(player);
            changed.add(player);
        }
        if (!changed.isEmpty()) {
            save();
            HookManager.membershipChanged(changed);
        }
        return changed;
    }

    private static boolean canAdd(Team team, UUID player) {
        return team != null && player != null && !team.getMembers().contains(player);
    }

    private static boolean canRemove(Team team, UUID player) {
        return team != null && player != null && team.getMembers().contains(player);
    }

    // ── persistence ───────────────────────────────────────────────────────────

    private static void load() {
        teams.clear();
        if (file == null || !Files.exists(file)) {
            save();
            return;
        }
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, TeamData> data = GSON.fromJson(reader, DATA_TYPE);
            if (data != null) {
                for (Map.Entry<String, TeamData> entry : data.entrySet()) {
                    String key = entry.getKey().toLowerCase(Locale.ROOT);
                    TeamData d = entry.getValue();
                    if (d == null) continue;

                    Set<UUID> members = new LinkedHashSet<>();
                    if (d.members != null) {
                        for (String raw : d.members) {
                            try {
                                members.add(UUID.fromString(raw));
                            } catch (IllegalArgumentException ex) {
                                Stella.LOGGER.warn("Invalid member UUID '{}' in team '{}', skipping.", raw, key);
                            }
                        }
                    }
                    String color = d.color != null ? d.color : defaultColor();
                    String displayName = d.displayName != null ? d.displayName : key;
                    teams.put(key, new Team(key, d.priority, members, displayName, color));
                }
            }
            Stella.LOGGER.info("teams.json loaded ({} team(s)).", teams.size());
        } catch (Exception e) {
            Stella.LOGGER.error("Failed to load teams.json, keeping last valid state: {}", e.getMessage());
        }
    }

    private static void save() {
        if (file == null) return;
        Map<String, TeamData> data = new LinkedHashMap<>();
        for (Team team : teams.values()) {
            TeamData d = new TeamData();
            d.priority = team.getPriority();
            d.displayName = team.getDisplayName();
            d.color = team.getColor();
            d.members = new ArrayList<>();
            for (UUID uuid : team.getMembers()) d.members.add(uuid.toString());
            data.put(team.getId(), d);
        }
        try (var writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(data, writer);
        } catch (Exception e) {
            Stella.LOGGER.error("Failed to save teams.json: {}", e.getMessage());
        }
    }
}
