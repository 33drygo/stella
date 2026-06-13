package dev.drygo.stella.api.event;

import dev.drygo.stella.team.Team;
import org.bukkit.event.HandlerList;

public class TeamCreateEvent extends TeamEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public TeamCreateEvent(Team team) {
        super(team);
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
