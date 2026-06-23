package dev.drygo.stella.hook;

import dev.drygo.stella.team.Team;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.UUID;

public abstract class Hook {

    public abstract String id();

    public abstract boolean canRegister();

    public void enable() {}

    public void disable() {}

    public void onJoin(ServerPlayerEntity player) {}

    public void onMembershipChange(UUID player) {}

    public void onTeamChange(Team team) {}
}
