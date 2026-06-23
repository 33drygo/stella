package dev.drygo.stella.hook;

import dev.drygo.stella.Stella;
import dev.drygo.stella.hook.autoteam.AutoTeamHook;
import dev.drygo.stella.hook.placeholder.PlaceholderHook;
import dev.drygo.stella.hook.scoreboard.ScoreboardHook;
import dev.drygo.stella.team.Team;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class HookManager {

    private static final List<Hook> active = new ArrayList<>();
    private static boolean placeholdersRegistered;

    private HookManager() {}

    public static void init() {
        List<Hook> all = new ArrayList<>(List.of(
                new ScoreboardHook(),
                new AutoTeamHook()));

        // Patbox Text Placeholder API — only touch its classes when the mod is present,
        // and only register once per JVM (Placeholders is a global static registry).
        if (FabricLoader.getInstance().isModLoaded("placeholder-api") && !placeholdersRegistered) {
            all.add(new PlaceholderHook());
        }

        for (Hook hook : all) {
            try {
                if (!hook.canRegister()) continue;
                hook.enable();
                active.add(hook);
                if (hook instanceof PlaceholderHook) placeholdersRegistered = true;
                Stella.LOGGER.info("Hook enabled: {}", hook.id());
            } catch (Throwable t) {
                Stella.LOGGER.warn("Failed to enable hook '{}': {}", hook.id(), t.getMessage());
            }
        }
    }

    public static void shutdown() {
        for (Hook hook : active) {
            try { hook.disable(); } catch (Throwable ignored) {}
        }
        active.clear();
    }

    public static void reload() {
        shutdown();
        init();
    }

    public static void handleJoin(ServerPlayerEntity player) {
        for (Hook hook : active) safe(hook, () -> hook.onJoin(player));
        membershipChanged(player.getUuid());
    }

    public static void membershipChanged(UUID player) {
        for (Hook hook : active) safe(hook, () -> hook.onMembershipChange(player));
    }

    public static void membershipChanged(Collection<UUID> players) {
        for (UUID player : players) membershipChanged(player);
    }

    public static void teamChanged(Team team) {
        for (Hook hook : active) safe(hook, () -> hook.onTeamChange(team));
    }

    private static void safe(Hook hook, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            Stella.LOGGER.warn("Hook '{}' error: {}", hook.id(), t.getMessage());
        }
    }
}
