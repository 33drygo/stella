package dev.drygo.stella.hook.placeholder;

import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TeamManager;
import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

// Touches eu.pb4 types, so only constructed when placeholder-api is present (see HookManager).
public class PlaceholderHook extends Hook {

    @Override
    public String id() {
        return "placeholder-api";
    }

    @Override
    public boolean canRegister() {
        return true;
    }

    @Override
    public void enable() {
        // No-arg, server-wide
        global("total_teams", () -> String.valueOf(TeamManager.getTeams().size()));
        global("total_players", () -> String.valueOf(TeamManager.getAllPlayersInTeams().size()));
        global("all_teams", () -> String.join(", ", TeamManager.getTeamIds()));

        // Team-targeted (argument = team id)
        teamArg("exists", team -> bool(team != null));
        teamArg("display", team -> team != null ? team.getDisplayName() : "null");
        teamArg("priority", team -> team != null ? String.valueOf(team.getPriority()) : "null");
        teamArg("color", team -> team != null ? team.getColor() : "null");
        teamArg("size", team -> team != null ? String.valueOf(team.getMembers().size()) : "null");

        // Player-targeted (argument = player name)
        playerArg("player_team", uuid -> mainField(uuid, Team::getId));
        playerArg("player_team_display", uuid -> mainField(uuid, Team::getDisplayName));
        playerArg("player_team_count", uuid -> String.valueOf(TeamManager.getTeamsOf(uuid).size()));
        playerArg("player_in_any_team", uuid -> bool(TeamManager.getTeamOf(uuid) != null));

        // argument = "<player>:<team>"
        register("player_in_team", (player, arg) -> {
            if (arg == null) return PlaceholderResult.invalid("missing <player>:<team>");
            String[] parts = arg.split(":", 2);
            if (parts.length != 2) return PlaceholderResult.invalid("expected <player>:<team>");
            UUID uuid = NameCache.resolveUuid(parts[0]);
            Team team = TeamManager.getTeam(parts[1]);
            if (uuid == null || team == null) return PlaceholderResult.value("null");
            return PlaceholderResult.value(bool(team.getMembers().contains(uuid)));
        });

        // Self (requires a player context)
        self("team", uuid -> mainField(uuid, Team::getId));
        self("team_display", uuid -> mainField(uuid, Team::getDisplayName));
        self("team_priority", uuid -> mainField(uuid, t -> String.valueOf(t.getPriority())));
        self("team_color", uuid -> mainField(uuid, Team::getColor));
        self("in_any_team", uuid -> bool(TeamManager.getTeamOf(uuid) != null));
        self("team_count", uuid -> String.valueOf(TeamManager.getTeamsOf(uuid).size()));
        self("teams_list", PlaceholderHook::teamsList);

        // argument = team id, checks the requesting player
        register("in_team", (player, arg) -> {
            if (player == null) return PlaceholderResult.invalid("no player");
            if (arg == null) return PlaceholderResult.invalid("missing team");
            Team team = TeamManager.getTeam(arg);
            return PlaceholderResult.value(bool(team != null && team.getMembers().contains(player.getUuid())));
        });
    }

    // ── registration helpers ────────────────────────────────────────────────

    private interface Handler {
        PlaceholderResult handle(ServerPlayerEntity player, String argument);
    }

    private void register(String path, Handler handler) {
        Placeholders.register(Identifier.of("stella", path), (ctx, arg) ->
                handler.handle(ctx.hasPlayer() ? ctx.player() : null, arg));
    }

    private void global(String path, java.util.function.Supplier<String> supplier) {
        register(path, (player, arg) -> PlaceholderResult.value(supplier.get()));
    }

    private void teamArg(String path, Function<Team, String> field) {
        register(path, (player, arg) -> {
            if (arg == null) return PlaceholderResult.invalid("missing team");
            return PlaceholderResult.value(field.apply(TeamManager.getTeam(arg)));
        });
    }

    private void playerArg(String path, Function<UUID, String> field) {
        register(path, (player, arg) -> {
            if (arg == null) return PlaceholderResult.invalid("missing player");
            UUID uuid = NameCache.resolveUuid(arg);
            return PlaceholderResult.value(uuid != null ? field.apply(uuid) : "null");
        });
    }

    private void self(String path, Function<UUID, String> field) {
        register(path, (player, arg) -> {
            if (player == null) return PlaceholderResult.invalid("no player");
            return PlaceholderResult.value(field.apply(player.getUuid()));
        });
    }

    // ── value helpers ────────────────────────────────────────────────────────

    private static String mainField(UUID uuid, Function<Team, String> field) {
        Team main = TeamManager.getTeamOf(uuid);
        return main != null ? field.apply(main) : "null";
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
