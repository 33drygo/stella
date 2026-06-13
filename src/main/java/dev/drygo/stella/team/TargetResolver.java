package dev.drygo.stella.team;

import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.team.manager.TeamManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

// Resolves target tokens to players: @all, @online, @team:<id>, or a player name.
public final class TargetResolver {

    private TargetResolver() {}

    public static final class Result {
        public final List<OfflinePlayer> players;
        public final String errorKey;

        private Result(List<OfflinePlayer> players, String errorKey) {
            this.players = players;
            this.errorKey = errorKey;
        }

        public boolean failed() { return errorKey != null; }
    }

    private static Result ok(List<OfflinePlayer> players) { return new Result(players, null); }
    private static Result error(String key)               { return new Result(List.of(), key); }

    public static List<String> completions() {
        List<String> out = new ArrayList<>(List.of("@all", "@online"));
        for (String id : TeamManager.getTeamIds()) out.add("@team:" + id);
        return out;
    }

    public static Result resolve(String token) {
        if (token == null || token.isBlank()) return error("team.target.unknown");

        String lower = token.toLowerCase(Locale.ROOT);

        if (lower.equals("@all")) {
            return ok(dedup(List.of(Bukkit.getOfflinePlayers())));
        }

        if (lower.equals("@online")) {
            return ok(dedup(new ArrayList<>(Bukkit.getOnlinePlayers())));
        }

        if (lower.startsWith("@team:")) {
            String id = token.substring("@team:".length());
            Team team = TeamManager.getTeam(id);
            if (team == null) return error("team.error.not_found");

            List<OfflinePlayer> members = new ArrayList<>();
            for (UUID uuid : team.getMembers()) members.add(Bukkit.getOfflinePlayer(uuid));
            return ok(members);
        }

        UUID uuid = NameCache.resolveUuid(token);
        if (uuid != null) return ok(List.of(Bukkit.getOfflinePlayer(uuid)));

        return error("team.target.unknown");
    }

    private static List<OfflinePlayer> dedup(List<? extends OfflinePlayer> input) {
        Map<UUID, OfflinePlayer> seen = new LinkedHashMap<>();
        for (OfflinePlayer p : input) seen.putIfAbsent(p.getUniqueId(), p);
        return new ArrayList<>(seen.values());
    }
}
