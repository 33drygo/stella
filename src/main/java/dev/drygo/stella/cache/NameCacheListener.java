package dev.drygo.stella.cache;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

// Keeps the name cache fresh as players join.
public class NameCacheListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        NameCache.record(event.getPlayer().getUniqueId(), event.getPlayer().getName());
    }
}
