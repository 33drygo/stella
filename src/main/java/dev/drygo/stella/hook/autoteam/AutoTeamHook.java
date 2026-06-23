package dev.drygo.stella.hook.autoteam;

import dev.drygo.stella.Stella;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.config.StellaConfig;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.TeamManager;
import net.minecraft.server.network.ServerPlayerEntity;

public class AutoTeamHook extends Hook {

    private String teamId;
    private boolean opBypass;

    @Override
    public String id() {
        return "auto_team";
    }

    @Override
    public boolean canRegister() {
        StellaConfig.AutoTeam cfg = ConfigManager.get().hooks.autoTeam;
        teamId = cfg.team;
        opBypass = cfg.opBypass;
        return cfg.enabled && teamId != null && !teamId.isBlank();
    }

    @Override
    public void onJoin(ServerPlayerEntity player) {
        if (opBypass && isOp(player)) return;
        if (TeamManager.getTeamOf(player.getUuid()) != null) return;
        TeamManager.addMember(teamId, player.getUuid());
    }

    private boolean isOp(ServerPlayerEntity player) {
        return Stella.getServer() != null
                && Stella.getServer().getPlayerManager().isOperator(player.getGameProfile());
    }
}
