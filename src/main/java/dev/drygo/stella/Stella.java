package dev.drygo.stella;

import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.command.StellaCommand;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.config.Messages;
import dev.drygo.stella.hook.HookManager;
import dev.drygo.stella.team.TeamManager;
import dev.drygo.stella.update.UpdateManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class Stella implements ModInitializer {

    public static final String MOD_ID = "stella";
    public static final Logger LOGGER = LoggerFactory.getLogger("Stella");

    private static volatile MinecraftServer server;

    @Override
    public void onInitialize() {
        Path dataDir = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
        ConfigManager.init(dataDir);
        NameCache.init(dataDir);
        TeamManager.init(dataDir);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                StellaCommand.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(srv -> {
            server = srv;
            NameCache.seedOnline();
            HookManager.init();
            UpdateManager.check();
            LOGGER.info("Stella enabled — version {}.", modVersion());
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> {
            HookManager.shutdown();
            TeamManager.shutdown();
            NameCache.shutdown();
            server = null;
            LOGGER.info("Stella disabled.");
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) -> {
            ServerPlayerEntity player = handler.player;
            NameCache.record(player.getUuid(), player.getGameProfile().getName());
            HookManager.handleJoin(player);
            notifyOpUpdate(player);
        });

        LOGGER.info("Stella initialized.");
    }

    public static void reload() {
        ConfigManager.reloadAll();
        TeamManager.reload();
        HookManager.reload();
    }

    public static MinecraftServer getServer() {
        return server;
    }

    public static String modVersion() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    private void notifyOpUpdate(ServerPlayerEntity player) {
        if (!ConfigManager.get().updateChecker.notifyOps) return;
        if (server == null || !server.getPlayerManager().isOperator(player.getGameProfile())) return;
        UpdateManager.getAvailable().ifPresent(latest -> player.sendMessage(
                Messages.text("update.available", "%current%", modVersion(), "%latest%", latest), false));
    }
}
