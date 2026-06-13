package dev.drygo.stella.api.event;

import dev.drygo.stella.team.Team;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

import java.util.UUID;

public abstract class PlayerTeamEvent extends Event implements Cancellable {

    private final UUID player;
    private final Team team;
    private boolean cancelled;

    protected PlayerTeamEvent(UUID player, Team team) {
        this.player = player;
        this.team = team;
    }

    public UUID getPlayer() {
        return player;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
