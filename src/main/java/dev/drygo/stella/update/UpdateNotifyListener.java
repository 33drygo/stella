package dev.drygo.stella.update;

import dev.drygo.stella.Stella;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.utils.ChatUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.List;

public class UpdateNotifyListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!player.isOp()) return;

        Stella plugin = Stella.getInstance();
        if (!plugin.getConfig().getBoolean("update-checker.notify-ops", true)) return;

        List<String> message = List.of(
                "%prefix% #FFD98CA new update is available!",
                "#C8D0E6Current: #E5E7EB%current% #5B86D9→ #C8D0E6Latest: #9BE0A8%latest%",
                "#7ea4edhttps://modrinth.com/plugin/stella-was-taken"
        );

        UpdateManager.getAvailable().ifPresent(latest -> {
            for (String line : message) {
                player.sendMessage(
                        ChatUtils.formatColor(
                                line.replace("%current%", plugin.getDescription().getVersion())
                                        .replace("%latest%", latest)
                                        .replace("%prefix%", ChatUtils.getPrefix())
                        )
                );
            }
        });
    }
}