package dev.drygo.stella.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.drygo.stella.Stella;
import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.config.Messages;
import dev.drygo.stella.hook.placeholder.PlaceholderTest;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TargetResolver;
import dev.drygo.stella.team.TeamManager;
import dev.drygo.stella.util.TextUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// All subcommands require permission level 2 (OP).
public final class StellaCommand {

    private static final int MEMBER_PREVIEW = 10;

    private static final SuggestionProvider<ServerCommandSource> TEAM_SUGGESTIONS =
            (ctx, builder) -> CommandSource.suggestMatching(TeamManager.getTeamIds(), builder);

    // Like TEAM_SUGGESTIONS but offers @all (every team) — used by delete/join/leave.
    private static final SuggestionProvider<ServerCommandSource> TEAM_ALL_SUGGESTIONS = (ctx, builder) -> {
        List<String> out = new ArrayList<>();
        out.add("@all");
        out.addAll(TeamManager.getTeamIds());
        return CommandSource.suggestMatching(out, builder);
    };

    private static final SuggestionProvider<ServerCommandSource> TARGET_SUGGESTIONS = (ctx, builder) -> {
        List<String> out = new ArrayList<>(TargetResolver.completions());
        if (Stella.getServer() != null) {
            for (ServerPlayerEntity p : Stella.getServer().getPlayerManager().getPlayerList()) {
                out.add(p.getGameProfile().getName());
            }
        }
        return CommandSource.suggestMatching(out, builder);
    };

    private static final SuggestionProvider<ServerCommandSource> PLAYER_SUGGESTIONS = (ctx, builder) -> {
        List<String> out = new ArrayList<>();
        if (Stella.getServer() != null) {
            for (ServerPlayerEntity p : Stella.getServer().getPlayerManager().getPlayerList()) {
                out.add(p.getGameProfile().getName());
            }
        }
        return CommandSource.suggestMatching(out, builder);
    };

    private StellaCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal("stella")
                .requires(source -> source.hasPermissionLevel(2))
                .executes(ctx -> { help(ctx.getSource()); return 1; })

                .then(CommandManager.literal("help")
                        .executes(ctx -> { help(ctx.getSource()); return 1; }))

                .then(CommandManager.literal("reload")
                        .executes(ctx -> {
                            Stella.reload();
                            feedback(ctx, Messages.text("reload.success"));
                            return 1;
                        }))

                .then(CommandManager.literal("list")
                        .executes(ctx -> { list(ctx.getSource()); return 1; }))

                .then(CommandManager.literal("info")
                        .executes(ctx -> { feedback(ctx, Messages.text("team.info.usage")); return 1; })
                        .then(CommandManager.literal("team")
                                .then(CommandManager.argument("team", StringArgumentType.word())
                                        .suggests(TEAM_SUGGESTIONS)
                                        .executes(ctx -> infoTeam(ctx, StringArgumentType.getString(ctx, "team")))))
                        .then(CommandManager.literal("player")
                                .then(CommandManager.argument("player", StringArgumentType.word())
                                        .suggests(PLAYER_SUGGESTIONS)
                                        .executes(ctx -> infoPlayer(ctx, StringArgumentType.getString(ctx, "player"))))))

                .then(CommandManager.literal("create")
                        .then(CommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> create(ctx, StringArgumentType.getString(ctx, "name"), null))
                                .then(CommandManager.argument("priority", IntegerArgumentType.integer())
                                        .executes(ctx -> create(ctx, StringArgumentType.getString(ctx, "name"),
                                                IntegerArgumentType.getInteger(ctx, "priority"))))))

                .then(CommandManager.literal("delete")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_ALL_SUGGESTIONS)
                                .executes(ctx -> delete(ctx, StringArgumentType.getString(ctx, "team")))))

                .then(CommandManager.literal("join")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_ALL_SUGGESTIONS)
                                .executes(ctx -> join(ctx, StringArgumentType.getString(ctx, "team"), null))
                                .then(CommandManager.argument("target", StringArgumentType.greedyString())
                                        .suggests(TARGET_SUGGESTIONS)
                                        .executes(ctx -> join(ctx, StringArgumentType.getString(ctx, "team"),
                                                StringArgumentType.getString(ctx, "target"))))))

                .then(CommandManager.literal("leave")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_ALL_SUGGESTIONS)
                                .executes(ctx -> leave(ctx, StringArgumentType.getString(ctx, "team"), null))
                                .then(CommandManager.argument("target", StringArgumentType.greedyString())
                                        .suggests(TARGET_SUGGESTIONS)
                                        .executes(ctx -> leave(ctx, StringArgumentType.getString(ctx, "team"),
                                                StringArgumentType.getString(ctx, "target"))))))

                .then(CommandManager.literal("setname")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_SUGGESTIONS)
                                .then(CommandManager.argument("name", StringArgumentType.greedyString())
                                        .executes(ctx -> setName(ctx, StringArgumentType.getString(ctx, "team"),
                                                StringArgumentType.getString(ctx, "name"))))))

                .then(CommandManager.literal("setcolor")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_SUGGESTIONS)
                                .then(CommandManager.argument("color", StringArgumentType.greedyString())
                                        .executes(ctx -> setColor(ctx, StringArgumentType.getString(ctx, "team"),
                                                StringArgumentType.getString(ctx, "color"))))))

                .then(CommandManager.literal("setpriority")
                        .then(CommandManager.argument("team", StringArgumentType.word())
                                .suggests(TEAM_SUGGESTIONS)
                                .then(CommandManager.argument("priority", IntegerArgumentType.integer())
                                        .executes(ctx -> setPriority(ctx, StringArgumentType.getString(ctx, "team"),
                                                IntegerArgumentType.getInteger(ctx, "priority"))))));

        // Gated: PlaceholderTest touches eu.pb4 types.
        if (FabricLoader.getInstance().isModLoaded("placeholder-api")) {
            root.then(CommandManager.literal("test")
                    .executes(ctx -> PlaceholderTest.run(ctx.getSource())));
        }

        dispatcher.register(root);
    }

    // ── subcommand bodies ─────────────────────────────────────────────────────

    private static void list(ServerCommandSource source) {
        if (TeamManager.getTeams().isEmpty()) {
            source.sendFeedback(() -> Messages.text("team.list.empty"), false);
            return;
        }
        source.sendFeedback(() -> Messages.text("team.list.header"), false);
        source.sendFeedback(() -> Messages.text("team.list.divider"), false);
        for (Team team : TeamManager.getTeams()) {
            source.sendFeedback(() -> Messages.text("team.list.entry",
                    "%team%", team.getId(),
                    "%priority%", String.valueOf(team.getPriority()),
                    "%members%", String.valueOf(team.getMembers().size())), false);
        }
    }

    private static int infoTeam(CommandContext<ServerCommandSource> ctx, String id) {
        Team team = requireTeam(ctx, id);
        if (team == null) return 0;
        ServerCommandSource source = ctx.getSource();

        source.sendFeedback(Text::empty, false);
        source.sendFeedback(() -> Messages.text("team.info.header",
                "%color%", team.getColor(), "%team%", team.getId()), false);
        source.sendFeedback(() -> Messages.text("team.info.divider"), false);
        infoLine(source, "Display name", team.getDisplayName());
        infoLine(source, "Color", colorSwatch(team.getColor()));
        infoLine(source, "Priority", String.valueOf(team.getPriority()));

        int total = team.getMembers().size();
        infoLine(source, "Members", String.valueOf(total));

        int shown = 0;
        for (UUID uuid : team.getMembers()) {
            if (shown >= MEMBER_PREVIEW) break;
            String name = NameCache.getNameOrUnknown(uuid);
            source.sendFeedback(() -> Messages.text("team.info.member", "%member%", name), false);
            shown++;
        }
        int hidden = total - MEMBER_PREVIEW;
        if (hidden > 0) {
            source.sendFeedback(() -> Messages.text("team.info.members_more", "%count%", String.valueOf(hidden)), false);
        }
        source.sendFeedback(Text::empty, false);
        return 1;
    }

    private static int infoPlayer(CommandContext<ServerCommandSource> ctx, String name) {
        ServerCommandSource source = ctx.getSource();
        UUID uuid = NameCache.resolveUuid(name);
        if (uuid == null) {
            source.sendError(Messages.text("team.target.unknown", "%target%", name));
            return 0;
        }
        String display = NameCache.getNameOrUnknown(uuid);
        List<Team> teams = TeamManager.getTeamsOf(uuid);

        source.sendFeedback(Text::empty, false);
        source.sendFeedback(() -> Messages.text("team.player.header", "%member%", display), false);
        source.sendFeedback(() -> Messages.text("team.player.divider"), false);
        if (teams.isEmpty()) {
            source.sendFeedback(() -> Messages.text("team.player.none", "%member%", display), false);
            source.sendFeedback(Text::empty, false);
            return 1;
        }
        for (int i = 0; i < teams.size(); i++) {
            Team team = teams.get(i);
            String key = i == 0 ? "team.player.main" : "team.player.entry";
            source.sendFeedback(() -> Messages.text(key,
                    "%team%", team.getId(),
                    "%color%", team.getColor(),
                    "%priority%", String.valueOf(team.getPriority())), false);
        }
        source.sendFeedback(Text::empty, false);
        return 1;
    }

    private static int create(CommandContext<ServerCommandSource> ctx, String id, Integer priority) {
        ServerCommandSource source = ctx.getSource();
        if (TeamManager.exists(id)) {
            source.sendError(Messages.text("team.create.exists", "%team%", id));
            return 0;
        }
        Team team = priority != null ? TeamManager.createTeam(id, priority) : TeamManager.createTeam(id);
        if (team == null) {
            source.sendError(Messages.text("team.create.invalid", "%team%", id));
            return 0;
        }
        feedback(ctx, Messages.text("team.create.success", "%team%", team.getId()));
        return 1;
    }

    private static int delete(CommandContext<ServerCommandSource> ctx, String id) {
        if (id.equalsIgnoreCase("@all")) {
            List<String> ids = TeamManager.getTeamIds();
            if (ids.isEmpty()) {
                ctx.getSource().sendError(Messages.text("team.list.empty"));
                return 0;
            }
            int count = 0;
            for (String teamId : ids) {
                if (TeamManager.deleteTeam(teamId)) count++;
            }
            feedback(ctx, Messages.text("team.delete.bulk", "%count%", String.valueOf(count)));
            return 1;
        }

        if (!TeamManager.deleteTeam(id)) {
            ctx.getSource().sendError(Messages.text("team.error.not_found", "%team%", id));
            return 0;
        }
        feedback(ctx, Messages.text("team.delete.success", "%team%", id.toLowerCase()));
        return 1;
    }

    private static int join(CommandContext<ServerCommandSource> ctx, String id, String target) {
        List<Team> teams = resolveTeams(ctx, id);
        if (teams == null) return 0;
        List<UUID> targets = resolveTargets(ctx, target);
        if (targets == null) return 0;

        if (teams.size() == 1) {
            Team team = teams.get(0);
            List<UUID> changed = TeamManager.addMembers(team.getId(), targets);
            if (changed.isEmpty()) {
                ctx.getSource().sendError(Messages.text("team.join.none", "%team%", team.getId()));
                return 0;
            }
            feedback(ctx, report("team.join.success", "team.join.bulk", targets, changed, team));
            return 1;
        }

        int changed = 0;
        for (Team team : teams) {
            changed += TeamManager.addMembers(team.getId(), targets).size();
        }
        if (changed == 0) {
            ctx.getSource().sendError(Messages.text("team.join.none", "%team%", id.toLowerCase()));
            return 0;
        }
        feedback(ctx, Messages.text("team.join.bulk_teams",
                "%count%", String.valueOf(changed), "%teams%", String.valueOf(teams.size())));
        return 1;
    }

    private static int leave(CommandContext<ServerCommandSource> ctx, String id, String target) {
        List<Team> teams = resolveTeams(ctx, id);
        if (teams == null) return 0;
        List<UUID> targets = resolveTargets(ctx, target);
        if (targets == null) return 0;

        if (teams.size() == 1) {
            Team team = teams.get(0);
            List<UUID> changed = TeamManager.removeMembers(team.getId(), targets);
            if (changed.isEmpty()) {
                ctx.getSource().sendError(Messages.text("team.leave.none", "%team%", team.getId()));
                return 0;
            }
            feedback(ctx, report("team.leave.success", "team.leave.bulk", targets, changed, team));
            return 1;
        }

        int changed = 0;
        for (Team team : teams) {
            changed += TeamManager.removeMembers(team.getId(), targets).size();
        }
        if (changed == 0) {
            ctx.getSource().sendError(Messages.text("team.leave.none", "%team%", id.toLowerCase()));
            return 0;
        }
        feedback(ctx, Messages.text("team.leave.bulk_teams",
                "%count%", String.valueOf(changed), "%teams%", String.valueOf(teams.size())));
        return 1;
    }

    private static int setName(CommandContext<ServerCommandSource> ctx, String id, String name) {
        Team team = requireTeam(ctx, id);
        if (team == null) return 0;
        TeamManager.setDisplayName(team.getId(), name);
        feedback(ctx, Messages.text("team.set.name", "%team%", team.getId(), "%value%", name));
        return 1;
    }

    private static int setColor(CommandContext<ServerCommandSource> ctx, String id, String color) {
        Team team = requireTeam(ctx, id);
        if (team == null) return 0;
        color = color.trim();
        if (!color.matches("#[A-Fa-f0-9]{6}")) {
            ctx.getSource().sendError(Messages.text("team.set.color_invalid", "%value%", color));
            return 0;
        }
        TeamManager.setColor(team.getId(), color);
        feedback(ctx, Messages.text("team.set.color", "%team%", team.getId(), "%value%", color));
        return 1;
    }

    private static int setPriority(CommandContext<ServerCommandSource> ctx, String id, int priority) {
        Team team = requireTeam(ctx, id);
        if (team == null) return 0;
        TeamManager.setPriority(team.getId(), priority);
        feedback(ctx, Messages.text("team.set.priority", "%team%", team.getId(), "%value%", String.valueOf(priority)));
        return 1;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    // Resolves the team argument to one or more teams. '@all' selects every team; any other
    // token resolves to a single team (with a not-found error otherwise). Returns null on error.
    private static List<Team> resolveTeams(CommandContext<ServerCommandSource> ctx, String id) {
        if (id.equalsIgnoreCase("@all")) {
            List<Team> all = TeamManager.getTeams();
            if (all.isEmpty()) {
                ctx.getSource().sendError(Messages.text("team.list.empty"));
                return null;
            }
            return all;
        }
        Team team = requireTeam(ctx, id);
        if (team == null) return null;
        return List.of(team);
    }

    private static Team requireTeam(CommandContext<ServerCommandSource> ctx, String id) {
        Team team = TeamManager.getTeam(id);
        if (team == null) {
            ctx.getSource().sendError(Messages.text("team.error.not_found", "%team%", String.valueOf(id)));
        }
        return team;
    }

    private static List<UUID> resolveTargets(CommandContext<ServerCommandSource> ctx, String token) {
        ServerCommandSource source = ctx.getSource();
        if (token == null || token.isBlank()) {
            ServerPlayerEntity self = source.getPlayer();
            if (self != null) return List.of(self.getUuid());
            source.sendError(Messages.text("team.target.required"));
            return null;
        }
        TargetResolver.Result result = TargetResolver.resolve(token);
        if (result.failed()) {
            source.sendError(Messages.text(result.errorKey,
                    "%target%", token, "%team%", result.errorArg != null ? result.errorArg : token));
            return null;
        }
        return result.players;
    }

    private static Text report(String singleKey, String bulkKey, List<UUID> targets, List<UUID> changed, Team team) {
        if (changed.size() == 1 && targets.size() == 1) {
            return Messages.text(singleKey,
                    "%member%", NameCache.getNameOrUnknown(changed.getFirst()),
                    "%team%", team.getId());
        }
        return Messages.text(bulkKey, "%count%", String.valueOf(changed.size()), "%team%", team.getId());
    }

    private static void infoLine(ServerCommandSource source, String field, String value) {
        source.sendFeedback(() -> Messages.text("team.info.line", "%field%", field, "%value%", value), false);
    }

    // Swatch in the team color followed by the hex digits (sans '#').
    private static String colorSwatch(String hex) {
        return hex + "■ #C8D0E6" + hex.substring(1);
    }

    private static void feedback(CommandContext<ServerCommandSource> ctx, Text message) {
        ctx.getSource().sendFeedback(() -> message, false);
    }

    private static void help(ServerCommandSource source) {
        String[] lines = {
                "",
                " #A9C8FF&lsτellα #5B86D9∙  #7ea4ed&lCOMMANDS",
                " #5B86D9&m                                          &r",
                " #5B86D9∙ #A9C8FF/stella list #C8D0E6- #E5E7EBList all teams",
                " #5B86D9∙ #A9C8FF/stella info team <team> #C8D0E6- #E5E7EBShow a team's details",
                " #5B86D9∙ #A9C8FF/stella info player <player> #C8D0E6- #E5E7EBShow a player's teams",
                " #5B86D9∙ #A9C8FF/stella create <id> [priority] #C8D0E6- #E5E7EBCreate a team",
                " #5B86D9∙ #A9C8FF/stella delete <team> #C8D0E6- #E5E7EBDelete a team — <team> may be @all",
                " #5B86D9∙ #A9C8FF/stella join <team> [target] #C8D0E6- #E5E7EBAdd member(s) — <team> @all · target @all @online @team:<id>",
                " #5B86D9∙ #A9C8FF/stella leave <team> [target] #C8D0E6- #E5E7EBRemove member(s) — <team> @all · target @all @online @team:<id>",
                " #5B86D9∙ #A9C8FF/stella setname <team> <name> #C8D0E6- #E5E7EBSet display name",
                " #5B86D9∙ #A9C8FF/stella setcolor <team> <#hex> #C8D0E6- #E5E7EBSet color",
                " #5B86D9∙ #A9C8FF/stella setpriority <team> <n> #C8D0E6- #E5E7EBSet priority",
                " #5B86D9∙ #A9C8FF/stella reload #C8D0E6- #E5E7EBReload configuration",
                ""
        };
        for (String line : lines) {
            source.sendFeedback(() -> TextUtils.parse(line), false);
        }
    }
}
