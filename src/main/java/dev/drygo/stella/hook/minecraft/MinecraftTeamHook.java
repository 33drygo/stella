package dev.drygo.stella.hook.minecraft;

import dev.drygo.stella.Stella;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.manager.TeamManager;
import dev.drygo.stella.utils.ChatUtils;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MinecraftTeamHook extends Hook {

    private Scoreboard board;
    private final Map<String, String> teamGroups = new HashMap<>(); // teamId(lower) -> scoreboard team name

    @Override
    public String id() {
        return "minecraft_team";
    }

    @Override
    public boolean canRegister() {
        return Stella.getInstance().getConfig().getBoolean("hooks.minecraft_team.enabled", false);
    }

    @Override
    public void enable() {
        board = Bukkit.getScoreboardManager().getMainScoreboard();
        loadMap();
        for (Player player : Bukkit.getOnlinePlayers()) onMembershipChange(player.getUniqueId());
    }

    @Override
    public void disable() {
        if (board == null) return;
        for (String sbName : teamGroups.values()) {
            org.bukkit.scoreboard.Team sb = board.getTeam(sbName);
            if (sb != null) sb.unregister();
        }
    }

    private void loadMap() {
        teamGroups.clear();
        ConfigurationSection section = Stella.getInstance().getConfig()
                .getConfigurationSection("hooks.minecraft_team.team_groups");
        if (section == null) return;
        for (String teamId : section.getKeys(false)) {
            String sbName = section.getString(teamId);
            if (sbName != null && !sbName.isBlank()) {
                teamGroups.put(teamId.toLowerCase(), sbName);
            }
        }
    }

    @Override
    public void onMembershipChange(UUID uuid) {
        if (board == null || teamGroups.isEmpty()) return;
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return; // only online players have nametags

        String name = player.getName();
        for (String sbName : teamGroups.values()) {
            org.bukkit.scoreboard.Team sb = board.getTeam(sbName);
            if (sb != null) sb.removeEntry(name);
        }

        Team main = TeamManager.getTeamOf(uuid);
        if (main == null) return;
        String sbName = teamGroups.get(main.getId());
        if (sbName != null) getOrCreate(sbName, main).addEntry(name);
    }

    @Override
    public void onTeamChange(Team team) {
        if (board == null) return;
        String sbName = teamGroups.get(team.getId());
        if (sbName != null) applyStyle(getOrCreate(sbName, team), team);
    }

    private org.bukkit.scoreboard.Team getOrCreate(String sbName, Team team) {
        org.bukkit.scoreboard.Team sb = board.getTeam(sbName);
        if (sb == null) sb = board.registerNewTeam(sbName);
        applyStyle(sb, team);
        return sb;
    }

    private void applyStyle(org.bukkit.scoreboard.Team sb, Team team) {
        sb.setPrefix(ChatUtils.formatColor(team.getColor()));
    }
}
