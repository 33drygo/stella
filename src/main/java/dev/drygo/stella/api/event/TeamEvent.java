package dev.drygo.stella.api.event;

import dev.drygo.stella.team.Team;
import org.bukkit.event.Event;

public abstract class TeamEvent extends Event {

    private final Team team;

    protected TeamEvent(Team team) {
        this.team = team;
    }

    public Team getTeam() {
        return team;
    }
}
