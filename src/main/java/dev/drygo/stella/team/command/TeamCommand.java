package dev.drygo.stella.team.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Single;
import co.aikar.commands.annotation.Subcommand;
import co.aikar.commands.annotation.Syntax;
import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TargetResolver;
import dev.drygo.stella.team.manager.TeamManager;
import dev.drygo.stella.utils.ChatUtils;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@CommandAlias("stella")
@CommandPermission("stella.team")
public class TeamCommand extends BaseCommand {

    private static final int MEMBER_PREVIEW = 10;

    @Subcommand("list")
    @CommandPermission("stella.team.list")
    public void onList(CommandSender sender) {
        if (TeamManager.getTeams().isEmpty()) {
            sender.sendMessage(ChatUtils.getMessage("team.list.empty", null));
            return;
        }

        sender.sendMessage(ChatUtils.getMessage("team.list.header", null));
        sender.sendMessage(ChatUtils.getMessage("team.list.divider", null));
        for (Team team : TeamManager.getTeams()) {
            sender.sendMessage(ChatUtils.getMessage("team.list.entry", null)
                    .replace("%team%", team.getId())
                    .replace("%color%", team.getColor())
                    .replace("%priority%", String.valueOf(team.getPriority()))
                    .replace("%members%", String.valueOf(team.getMembers().size())));
        }
    }

    @Subcommand("info")
    @CommandPermission("stella.team.list")
    public void onInfo(CommandSender sender) {
        sender.sendMessage(ChatUtils.getMessage("team.info.usage", null));
    }

    @Subcommand("info team")
    @CommandPermission("stella.team.list")
    @Syntax("<team>")
    @CommandCompletion("@teams")
    public void onInfoTeam(CommandSender sender, @Single String id) {
        Team team = requireTeam(sender, id);
        if (team == null) return;
        showTeamInfo(sender, team);
    }

    @Subcommand("info player")
    @CommandPermission("stella.team.list")
    @Syntax("<player>")
    @CommandCompletion("@players")
    public void onInfoPlayer(CommandSender sender, @Single String name) {
        showPlayerInfo(sender, name);
    }

    private void showTeamInfo(CommandSender sender, Team team) {
        sender.sendMessage("");
        sender.sendMessage(ChatUtils.getMessage("team.info.header", null)
                .replace("%team%", team.getId())
                .replace("%color%", ChatUtils.formatColor(team.getColor())));
        sender.sendMessage(ChatUtils.getMessage("team.info.divider", null));
        infoLine(sender, "Display name", team.getDisplayName());
        infoLine(sender, "Color", colorSwatch(team.getColor()));
        infoLine(sender, "Priority", String.valueOf(team.getPriority()));

        int total = team.getMembers().size();
        infoLine(sender, "Members", String.valueOf(total));

        int shown = 0;
        for (UUID uuid : team.getMembers()) {
            if (shown >= MEMBER_PREVIEW) break;
            sender.sendMessage(ChatUtils.getMessage("team.info.member", null)
                    .replace("%member%", NameCache.getNameOrUnknown(uuid)));
            shown++;
        }
        int hidden = total - MEMBER_PREVIEW;
        if (hidden > 0) {
            sender.sendMessage(ChatUtils.getMessage("team.info.members_more", null)
                    .replace("%count%", String.valueOf(hidden)));
        }
        sender.sendMessage("");
    }

    private void showPlayerInfo(CommandSender sender, String name) {
        UUID uuid = NameCache.resolveUuid(name);
        if (uuid == null) {
            sender.sendMessage(ChatUtils.getMessage("team.target.unknown", null).replace("%target%", name));
            return;
        }

        String display = NameCache.getNameOrUnknown(uuid);
        List<Team> teams = TeamManager.getTeamsOf(uuid);

        sender.sendMessage("");
        sender.sendMessage(ChatUtils.getMessage("team.player.header", null).replace("%member%", display));
        sender.sendMessage(ChatUtils.getMessage("team.player.divider", null));
        if (teams.isEmpty()) {
            sender.sendMessage(ChatUtils.getMessage("team.player.none", null).replace("%member%", display));
            sender.sendMessage("");
            return;
        }
        for (int i = 0; i < teams.size(); i++) {
            Team team = teams.get(i);
            String key = i == 0 ? "team.player.main" : "team.player.entry";
            sender.sendMessage(ChatUtils.getMessage(key, null)
                    .replace("%team%", team.getId())
                    .replace("%color%", ChatUtils.formatColor(team.getColor()))
                    .replace("%priority%", String.valueOf(team.getPriority())));
        }
        sender.sendMessage("");
    }

    private void infoLine(CommandSender sender, String field, String value) {
        sender.sendMessage(ChatUtils.getMessage("team.info.line", null)
                .replace("%field%", field).replace("%value%", value));
    }

    // Color preview: a swatch in the team color followed by the hex (sans '#', which the
    // color parser would otherwise consume).
    private String colorSwatch(String hex) {
        return ChatUtils.formatColor(hex + "■ #C8D0E6" + hex.replace("#", ""));
    }

    @Subcommand("create")
    @CommandPermission("stella.team.create")
    @Syntax("<name> [priority]")
    @CommandCompletion("<name> <priority>")
    public void onCreate(CommandSender sender, @Single String id, @Optional Integer priority) {
        if (TeamManager.exists(id)) {
            sender.sendMessage(ChatUtils.getMessage("team.create.exists", null).replace("%team%", id));
            return;
        }

        Team team = priority != null ? TeamManager.createTeam(id, priority) : TeamManager.createTeam(id);
        if (team == null) {
            sender.sendMessage(ChatUtils.getMessage("team.create.invalid", null).replace("%team%", String.valueOf(id)));
            return;
        }

        sender.sendMessage(ChatUtils.getMessage("team.create.success", null).replace("%team%", team.getId()));
    }

    @Subcommand("delete")
    @CommandPermission("stella.team.delete")
    @Syntax("<team>")
    @CommandCompletion("@teams_all")
    public void onDelete(CommandSender sender, @Single String id) {
        if (id.equalsIgnoreCase("@all")) {
            List<String> ids = TeamManager.getTeamIds();
            if (ids.isEmpty()) {
                sender.sendMessage(ChatUtils.getMessage("team.list.empty", null));
                return;
            }
            int count = 0;
            for (String teamId : ids) {
                if (TeamManager.deleteTeam(teamId)) count++;
            }
            sender.sendMessage(ChatUtils.getMessage("team.delete.bulk", null).replace("%count%", String.valueOf(count)));
            return;
        }

        if (!TeamManager.deleteTeam(id)) {
            sender.sendMessage(ChatUtils.getMessage("team.error.not_found", null).replace("%team%", id));
            return;
        }
        sender.sendMessage(ChatUtils.getMessage("team.delete.success", null).replace("%team%", id.toLowerCase()));
    }

    @Subcommand("join")
    @CommandPermission("stella.team.join")
    @Syntax("<team> [target]")
    @CommandCompletion("@teams_all @targets")
    public void onJoin(CommandSender sender, @Single String id, @Optional @Single String target) {
        List<Team> teams = resolveTeams(sender, id);
        if (teams == null) return;

        List<OfflinePlayer> targets = resolveTargets(sender, target);
        if (targets == null) return;

        int changed = 0;
        for (Team team : teams) {
            for (OfflinePlayer p : targets) {
                if (TeamManager.addMember(team.getId(), p.getUniqueId())) changed++;
            }
        }

        if (changed == 0) {
            sender.sendMessage(ChatUtils.getMessage("team.join.none", null).replace("%team%", teamLabel(id, teams)));
            return;
        }

        if (teams.size() == 1) {
            sender.sendMessage(reportMessage("team.join.success", "team.join.bulk", targets, changed, teams.get(0)));
        } else {
            sender.sendMessage(ChatUtils.getMessage("team.join.bulk_teams", null)
                    .replace("%count%", String.valueOf(changed))
                    .replace("%teams%", String.valueOf(teams.size())));
        }
    }

    @Subcommand("leave")
    @CommandPermission("stella.team.leave")
    @Syntax("<team> [target]")
    @CommandCompletion("@teams_all @targets")
    public void onLeave(CommandSender sender, @Single String id, @Optional @Single String target) {
        List<Team> teams = resolveTeams(sender, id);
        if (teams == null) return;

        List<OfflinePlayer> targets = resolveTargets(sender, target);
        if (targets == null) return;

        int changed = 0;
        for (Team team : teams) {
            for (OfflinePlayer p : targets) {
                if (TeamManager.removeMember(team.getId(), p.getUniqueId())) changed++;
            }
        }

        if (changed == 0) {
            sender.sendMessage(ChatUtils.getMessage("team.leave.none", null).replace("%team%", teamLabel(id, teams)));
            return;
        }

        if (teams.size() == 1) {
            sender.sendMessage(reportMessage("team.leave.success", "team.leave.bulk", targets, changed, teams.get(0)));
        } else {
            sender.sendMessage(ChatUtils.getMessage("team.leave.bulk_teams", null)
                    .replace("%count%", String.valueOf(changed))
                    .replace("%teams%", String.valueOf(teams.size())));
        }
    }

    @Subcommand("setname")
    @CommandPermission("stella.team.setname")
    @Syntax("<team> <name>")
    @CommandCompletion("@teams <name>")
    public void onSetName(CommandSender sender, @Single String id, String name) {
        Team team = requireTeam(sender, id);
        if (team == null) return;

        TeamManager.setDisplayName(team.getId(), name);
        sender.sendMessage(ChatUtils.getMessage("team.set.name", null)
                .replace("%team%", team.getId()).replace("%value%", name));
    }

    @Subcommand("setcolor")
    @CommandPermission("stella.team.setcolor")
    @Syntax("<team> <#hex>")
    @CommandCompletion("@teams <#hex>")
    public void onSetColor(CommandSender sender, @Single String id, @Single String color) {
        Team team = requireTeam(sender, id);
        if (team == null) return;

        if (!color.matches("#[A-Fa-f0-9]{6}")) {
            sender.sendMessage(ChatUtils.getMessage("team.set.color_invalid", null).replace("%value%", color));
            return;
        }

        TeamManager.setColor(team.getId(), color);
        sender.sendMessage(ChatUtils.getMessage("team.set.color", null)
                .replace("%team%", team.getId()).replace("%value%", color));
    }

    @Subcommand("setpriority")
    @CommandPermission("stella.team.setpriority")
    @Syntax("<team> <priority>")
    @CommandCompletion("@teams <priority>")
    public void onSetPriority(CommandSender sender, @Single String id, int priority) {
        Team team = requireTeam(sender, id);
        if (team == null) return;

        TeamManager.setPriority(team.getId(), priority);
        sender.sendMessage(ChatUtils.getMessage("team.set.priority", null)
                .replace("%team%", team.getId()).replace("%value%", String.valueOf(priority)));
    }

    // Resolves the team argument to one or more teams. '@all' selects every team; any other
    // token resolves to a single team (with a not-found error otherwise). Returns null on error.
    private List<Team> resolveTeams(CommandSender sender, String id) {
        if (id.equalsIgnoreCase("@all")) {
            List<Team> all = TeamManager.getTeams();
            if (all.isEmpty()) {
                sender.sendMessage(ChatUtils.getMessage("team.list.empty", null));
                return null;
            }
            return all;
        }

        Team team = requireTeam(sender, id);
        if (team == null) return null;
        return List.of(team);
    }

    private String teamLabel(String id, List<Team> teams) {
        return teams.size() == 1 ? teams.get(0).getId() : id.toLowerCase();
    }

    private Team requireTeam(CommandSender sender, String id) {
        Team team = TeamManager.getTeam(id);
        if (team == null) {
            sender.sendMessage(ChatUtils.getMessage("team.error.not_found", null).replace("%team%", String.valueOf(id)));
        }
        return team;
    }

    private List<OfflinePlayer> resolveTargets(CommandSender sender, String token) {
        if (token == null || token.isBlank()) {
            if (sender instanceof Player player) return List.of(player);
            sender.sendMessage(ChatUtils.getMessage("team.target.required", null));
            return null;
        }

        TargetResolver.Result result = TargetResolver.resolve(token);
        if (result.failed()) {
            sender.sendMessage(ChatUtils.getMessage(result.errorKey, null)
                    .replace("%target%", token).replace("%team%", token.replace("@team:", "")));
            return null;
        }
        return result.players;
    }

    private String reportMessage(String singleKey, String bulkKey, List<OfflinePlayer> targets, int count, Team team) {
        if (count == 1 && targets.size() == 1) {
            return ChatUtils.getMessage(singleKey, null)
                    .replace("%member%", NameCache.getNameOrUnknown(targets.get(0).getUniqueId()))
                    .replace("%team%", team.getId());
        }
        return ChatUtils.getMessage(bulkKey, null)
                .replace("%count%", String.valueOf(count))
                .replace("%team%", team.getId());
    }
}
