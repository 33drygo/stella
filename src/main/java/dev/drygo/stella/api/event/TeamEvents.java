package dev.drygo.stella.api.event;

import dev.drygo.stella.team.Team;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.util.ActionResult;

import java.util.UUID;

public final class TeamEvents {

    private TeamEvents() {}

    @FunctionalInterface
    public interface PlayerJoinTeam {
        // FAIL cancels; anything else allows the join.
        ActionResult onJoin(UUID player, Team team);
    }

    @FunctionalInterface
    public interface PlayerLeaveTeam {
        // FAIL cancels; anything else allows the leave.
        ActionResult onLeave(UUID player, Team team);
    }

    @FunctionalInterface
    public interface TeamCreated {
        void onCreate(Team team);
    }

    @FunctionalInterface
    public interface TeamDeleted {
        void onDelete(Team team);
    }

    public static final Event<PlayerJoinTeam> PLAYER_JOIN_TEAM = EventFactory.createArrayBacked(
            PlayerJoinTeam.class,
            callbacks -> (player, team) -> {
                for (PlayerJoinTeam callback : callbacks) {
                    ActionResult result = callback.onJoin(player, team);
                    if (result == ActionResult.FAIL) return ActionResult.FAIL;
                }
                return ActionResult.PASS;
            });

    public static final Event<PlayerLeaveTeam> PLAYER_LEAVE_TEAM = EventFactory.createArrayBacked(
            PlayerLeaveTeam.class,
            callbacks -> (player, team) -> {
                for (PlayerLeaveTeam callback : callbacks) {
                    ActionResult result = callback.onLeave(player, team);
                    if (result == ActionResult.FAIL) return ActionResult.FAIL;
                }
                return ActionResult.PASS;
            });

    public static final Event<TeamCreated> TEAM_CREATED = EventFactory.createArrayBacked(
            TeamCreated.class,
            callbacks -> team -> {
                for (TeamCreated callback : callbacks) callback.onCreate(team);
            });

    public static final Event<TeamDeleted> TEAM_DELETED = EventFactory.createArrayBacked(
            TeamDeleted.class,
            callbacks -> team -> {
                for (TeamDeleted callback : callbacks) callback.onDelete(team);
            });
}
