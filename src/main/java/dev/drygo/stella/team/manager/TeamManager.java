package dev.drygo.stella.team.manager;

import dev.drygo.stella.Stella;
import dev.drygo.stella.api.event.PlayerJoinTeamEvent;
import dev.drygo.stella.api.event.PlayerLeaveTeamEvent;
import dev.drygo.stella.api.event.TeamCreateEvent;
import dev.drygo.stella.api.event.TeamDeleteEvent;
import dev.drygo.stella.hook.HookManager;
import dev.drygo.stella.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class TeamManager {

    private static Stella plugin;
    private static File file;

    private static final Map<String, Team> teams = new LinkedHashMap<>();

    public static void init() {
        plugin = Stella.getInstance();
        file = new File(plugin.getDataFolder(), "teams.yml");
        load();
    }

    public static void reload() {
        load();
    }

    public static void shutdown() {
        save();
    }

    private static String defaultColor() {
        return plugin.getConfig().getString("teams.default-color", "#FFFFFF");
    }

    private static int defaultPriority() {
        return plugin.getConfig().getInt("teams.default-priority", 0);
    }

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
        for (Team team : getTeams()) {
            all.addAll(team.getMembers());
        }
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

    public static Team createTeam(String id) {
        return createTeam(id, defaultPriority());
    }

    public static Team createTeam(String id, int priority) {
        if (id == null || id.isBlank()) return null;
        String key = id.toLowerCase(Locale.ROOT);
        if (teams.containsKey(key)) return null;

        Team team = new Team(key, priority, new LinkedHashSet<>(), key, defaultColor());
        teams.put(key, team);
        save();
        Bukkit.getPluginManager().callEvent(new TeamCreateEvent(team));
        return team;
    }

    public static boolean deleteTeam(String id) {
        if (id == null) return false;
        Team team = teams.remove(id.toLowerCase(Locale.ROOT));
        if (team == null) return false;

        save();
        Bukkit.getPluginManager().callEvent(new TeamDeleteEvent(team));
        HookManager.membershipChanged(new ArrayList<>(team.getMembers()));
        return true;
    }

    public static boolean addMember(String teamId, UUID player) {
        Team team = getTeam(teamId);
        if (team == null || player == null || team.getMembers().contains(player)) return false;

        PlayerJoinTeamEvent event = new PlayerJoinTeamEvent(player, team);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return false;

        team.addMember(player);
        save();
        HookManager.membershipChanged(player);
        return true;
    }

    public static boolean removeMember(String teamId, UUID player) {
        Team team = getTeam(teamId);
        if (team == null || player == null || !team.getMembers().contains(player)) return false;

        PlayerLeaveTeamEvent event = new PlayerLeaveTeamEvent(player, team);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) return false;

        team.removeMember(player);
        save();
        HookManager.membershipChanged(player);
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

    private static void load() {
        try {
            if (!file.exists()) {
                save();
                return;
            }

            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            Map<String, Team> parsed = new LinkedHashMap<>();

            ConfigurationSection root = config.getConfigurationSection("teams");
            if (root != null) {
                for (String key : root.getKeys(false)) {
                    ConfigurationSection node = root.getConfigurationSection(key);
                    if (node == null) continue;

                    int priority      = node.getInt("priority", 0);
                    String displayName = node.getString("display-name", key);
                    String color       = node.getString("color", defaultColor());

                    Set<UUID> members = new LinkedHashSet<>();
                    for (String raw : node.getStringList("members")) {
                        try {
                            members.add(UUID.fromString(raw));
                        } catch (IllegalArgumentException ex) {
                            plugin.getLogger().warning("Invalid member UUID '" + raw + "' in team '" + key + "', skipping.");
                        }
                    }

                    parsed.put(key.toLowerCase(Locale.ROOT),
                            new Team(key.toLowerCase(Locale.ROOT), priority, members, displayName, color));
                }
            }

            teams.clear();
            teams.putAll(parsed);
            plugin.getLogger().info("teams.yml loaded (" + teams.size() + " team(s)).");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load teams.yml, keeping last valid state: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void save() {
        try {
            FileConfiguration config = new YamlConfiguration();
            for (Team team : teams.values()) {
                String base = "teams." + team.getId() + ".";
                config.set(base + "priority", team.getPriority());
                config.set(base + "display-name", team.getDisplayName());
                config.set(base + "color", team.getColor());

                List<String> members = new ArrayList<>();
                for (UUID uuid : team.getMembers()) members.add(uuid.toString());
                config.set(base + "members", members);
            }
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save teams.yml: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
