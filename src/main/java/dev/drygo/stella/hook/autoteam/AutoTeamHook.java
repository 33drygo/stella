package dev.drygo.stella.hook.autoteam;

import dev.drygo.stella.Stella;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.manager.TeamManager;
import org.bukkit.entity.Player;

// Puts a player with no team into a configured team when they join.
// OPs (when op_bypass is set) and holders of the bypass permission are exempt.
public class AutoTeamHook extends Hook {

    private static final String BYPASS_PERMISSION = "stella.autoteam.bypass";

    private String teamId;
    private boolean opBypass;

    @Override
    public String id() {
        return "auto_team";
    }

    @Override
    public boolean canRegister() {
        var config = Stella.getInstance().getConfig();
        teamId = config.getString("hooks.auto_team.team", "");
        opBypass = config.getBoolean("hooks.auto_team.op_bypass", false);
        return config.getBoolean("hooks.auto_team.enabled", false)
                && teamId != null && !teamId.isBlank();
    }

    @Override
    public void onJoin(Player player) {
        if (opBypass && player.isOp()) return;
        if (player.hasPermission(BYPASS_PERMISSION)) return;
        if (TeamManager.getTeamOf(player.getUniqueId()) != null) return;

        TeamManager.addMember(teamId, player.getUniqueId());
    }
}
