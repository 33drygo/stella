package dev.drygo.stella.api.event;

import dev.drygo.stella.team.Team;
import org.bukkit.event.HandlerList;

import java.util.UUID;

public class PlayerLeaveTeamEvent extends PlayerTeamEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public PlayerLeaveTeamEvent(UUID player, Team team) {
        super(player, team);
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
