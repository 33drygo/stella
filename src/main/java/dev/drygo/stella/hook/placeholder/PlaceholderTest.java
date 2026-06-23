package dev.drygo.stella.hook.placeholder;

import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.TeamManager;
import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.Placeholders;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

// Renders every Stella placeholder for /stella test. Self placeholders use the sender;
// player_* placeholders use the next connected player, or the sender if there is none.
public final class PlaceholderTest {

    private PlaceholderTest() {}

    public static int run(ServerCommandSource source) {
        ServerPlayerEntity self = source.getPlayer();
        String selfName = self != null ? self.getGameProfile().getName() : null;
        String other = nextOther(source, selfName);
        String team = sampleTeam(self);

        Text parsed = Placeholders.parseText(
                Text.literal(build(selfName, other, team)), PlaceholderContext.of(source));
        source.sendFeedback(() -> parsed, false);
        return 1;
    }

    private static String nextOther(ServerCommandSource source, String selfName) {
        for (ServerPlayerEntity p : source.getServer().getPlayerManager().getPlayerList()) {
            String name = p.getGameProfile().getName();
            if (selfName == null || !name.equals(selfName)) return name;
        }
        return selfName != null ? selfName : "Sender";
    }

    private static String sampleTeam(ServerPlayerEntity self) {
        Team main = self != null ? TeamManager.getTeamOf(self.getUuid()) : null;
        if (main != null) return main.getId();
        List<String> ids = TeamManager.getTeamIds();
        return ids.isEmpty() ? "example" : ids.get(0);
    }

    private static String build(String selfName, String other, String team) {
        StringBuilder sb = new StringBuilder();
        sb.append("§7=== Stella placeholders §8(self=").append(selfName != null ? selfName : "console")
                .append(", other=").append(other).append(", team=").append(team).append(")§7 ===\n");

        // global
        line(sb, "total_teams", "%stella:total_teams%");
        line(sb, "total_players", "%stella:total_players%");
        line(sb, "all_teams", "%stella:all_teams%");
        // self (sender context)
        line(sb, "team", "%stella:team%");
        line(sb, "team_display", "%stella:team_display%");
        line(sb, "team_priority", "%stella:team_priority%");
        line(sb, "team_color", "%stella:team_color%");
        line(sb, "in_any_team", "%stella:in_any_team%");
        line(sb, "team_count", "%stella:team_count%");
        line(sb, "teams_list", "%stella:teams_list%");
        line(sb, "in_team " + team, "%stella:in_team " + team + "%");
        // team-argument
        line(sb, "exists " + team, "%stella:exists " + team + "%");
        line(sb, "display " + team, "%stella:display " + team + "%");
        line(sb, "priority " + team, "%stella:priority " + team + "%");
        line(sb, "color " + team, "%stella:color " + team + "%");
        line(sb, "size " + team, "%stella:size " + team + "%");
        // other player
        line(sb, "player_team " + other, "%stella:player_team " + other + "%");
        line(sb, "player_team_display " + other, "%stella:player_team_display " + other + "%");
        line(sb, "player_team_count " + other, "%stella:player_team_count " + other + "%");
        line(sb, "player_in_any_team " + other, "%stella:player_in_any_team " + other + "%");
        line(sb, "player_in_team " + other + ":" + team, "%stella:player_in_team " + other + ":" + team + "%");
        return sb.toString();
    }

    private static void line(StringBuilder sb, String label, String placeholder) {
        sb.append("§8").append(label).append(": §r").append(placeholder).append('\n');
    }
}
