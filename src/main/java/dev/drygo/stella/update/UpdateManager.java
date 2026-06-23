package dev.drygo.stella.update;

import dev.drygo.stella.Stella;
import dev.drygo.stella.config.ConfigManager;

import java.util.Optional;

public final class UpdateManager {

    private static volatile Optional<String> available = Optional.empty();

    private UpdateManager() {}

    public static void check() {
        if (!ConfigManager.get().updateChecker.enabled) return;

        Thread thread = new Thread(() -> {
            Optional<String> latest = ModrinthUpdateChecker.latestVersion(Stella.modVersion());
            available = latest;
            latest.ifPresent(version -> {
                Stella.LOGGER.info("A new version of Stella is available: {} (current {})", version, Stella.modVersion());
                Stella.LOGGER.info("Download: https://modrinth.com/mod/stella-was-taken");
            });
        }, "Stella-UpdateChecker");
        thread.setDaemon(true);
        thread.start();
    }

    public static Optional<String> getAvailable() {
        return available;
    }
}
