package dev.drygo.stella.hook.scoreboard;

import dev.drygo.stella.Stella;
import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TeamManager;
import dev.drygo.stella.util.TextUtils;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// teamGroups maps a Stella team id to a scoreboard team name (max 16 chars).
public class ScoreboardHook extends Hook {

    private final Map<String, String> teamGroups = new HashMap<>(); // teamId(lower) -> scoreboard team name

    @Override
    public String id() {
        return "scoreboard";
    }

    @Override
    public boolean canRegister() {
        return ConfigManager.get().hooks.scoreboard.enabled;
    }

    @Override
    public void enable() {
        loadMap();
        Scoreboard board = scoreboard();
        if (board == null) return;
        for (ServerPlayerEntity player : Stella.getServer().getPlayerManager().getPlayerList()) {
            onMembershipChange(player.getUuid());
        }
    }

    @Override
    public void disable() {
        Scoreboard board = scoreboard();
        if (board == null) return;
        for (String sbName : teamGroups.values()) {
            net.minecraft.scoreboard.Team sb = board.getTeam(sbName);
            if (sb != null) board.removeTeam(sb);
        }
    }

    private void loadMap() {
        teamGroups.clear();
        ConfigManager.get().hooks.scoreboard.teamGroups.forEach((teamId, sbName) -> {
            if (sbName != null && !sbName.isBlank()) {
                teamGroups.put(teamId.toLowerCase(), sbName);
            }
        });
    }

    @Override
    public void onMembershipChange(UUID uuid) {
        Scoreboard board = scoreboard();
        if (board == null || teamGroups.isEmpty()) return;

        String name = NameCache.getName(uuid);
        if (name == null) return;

        for (String sbName : teamGroups.values()) {
            net.minecraft.scoreboard.Team sb = board.getTeam(sbName);
            if (sb != null && sb.getPlayerList().contains(name)) {
                board.removeScoreHolderFromTeam(name, sb);
            }
        }

        Team main = TeamManager.getTeamOf(uuid);
        if (main == null) return;
        String sbName = teamGroups.get(main.getId());
        if (sbName != null) {
            board.addScoreHolderToTeam(name, getOrCreate(board, sbName, main));
        }
    }

    @Override
    public void onTeamChange(Team team) {
        Scoreboard board = scoreboard();
        if (board == null) return;
        String sbName = teamGroups.get(team.getId());
        if (sbName != null) applyStyle(getOrCreate(board, sbName, team), team);
    }

    private net.minecraft.scoreboard.Team getOrCreate(Scoreboard board, String sbName, Team team) {
        net.minecraft.scoreboard.Team sb = board.getTeam(sbName);
        if (sb == null) sb = board.addTeam(sbName);
        applyStyle(sb, team);
        return sb;
    }

    private void applyStyle(net.minecraft.scoreboard.Team sb, Team team) {
        int rgb = TextUtils.parseHex(team.getColor());
        if (rgb >= 0) {
            Formatting nearest = TextUtils.nearestFormatting(rgb);
            sb.setColor(nearest);                       // colors the nametag
            sb.setPrefix(TextUtils.parse(team.getColor())); // carries the exact hex as a prefix
        } else {
            sb.setPrefix(Text.empty());
        }
    }

    private Scoreboard scoreboard() {
        MinecraftServer server = Stella.getServer();
        return server != null ? server.getScoreboard() : null;
    }
}
