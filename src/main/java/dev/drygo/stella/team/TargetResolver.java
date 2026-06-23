package dev.drygo.stella.team;

import dev.drygo.stella.Stella;
import dev.drygo.stella.cache.NameCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

// Resolves a target token to player UUIDs: @all, @online, @team:<id>, or a name.
public final class TargetResolver {

    private TargetResolver() {}

    public static final class Result {
        public final List<UUID> players;
        public final String errorKey;
        public final String errorArg;

        private Result(List<UUID> players, String errorKey, String errorArg) {
            this.players = players;
            this.errorKey = errorKey;
            this.errorArg = errorArg;
        }

        public boolean failed() {
            return errorKey != null;
        }
    }

    private static Result ok(List<UUID> players) {
        return new Result(players, null, null);
    }

    private static Result error(String key, String arg) {
        return new Result(List.of(), key, arg);
    }

    public static List<String> completions() {
        List<String> out = new ArrayList<>(List.of("@all", "@online"));
        for (String id : TeamManager.getTeamIds()) out.add("@team:" + id);
        return out;
    }

    public static Result resolve(String token) {
        if (token == null || token.isBlank()) return error("team.target.unknown", token);

        token = token.trim();
        String lower = token.toLowerCase(Locale.ROOT);
        MinecraftServer server = Stella.getServer();

        if (lower.equals("@online")) {
            List<UUID> out = new ArrayList<>();
            if (server != null) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    out.add(player.getUuid());
                }
            }
            return ok(out);
        }

        if (lower.equals("@all")) {
            Set<UUID> out = new LinkedHashSet<>();
            if (server != null) {
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    out.add(player.getUuid());
                }
            }
            out.addAll(NameCache.knownUuids());
            out.addAll(TeamManager.getAllPlayersInTeams());
            return ok(new ArrayList<>(out));
        }

        if (lower.startsWith("@team:")) {
            String id = token.substring("@team:".length());
            Team team = TeamManager.getTeam(id);
            if (team == null) return error("team.error.not_found", id);
            return ok(new ArrayList<>(team.getMembers()));
        }

        UUID uuid = NameCache.resolveUuid(token);
        if (uuid != null) return ok(List.of(uuid));

        return error("team.target.unknown", token);
    }
}
