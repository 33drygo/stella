package dev.drygo.stella.cache;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.drygo.stella.Stella;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class NameCache {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();
    private static final long FLUSH_INTERVAL_TICKS = 600L; // 30s

    private static final Object LOCK = new Object();

    private static Stella plugin;
    private static File file;
    private static BukkitTask flushTask;
    private static boolean dirty;

    private static final Map<UUID, String> byUuid = new HashMap<>();
    private static final Map<String, UUID> byName = new HashMap<>(); // key: lowercase name

    private NameCache() {}

    public static void init() {
        plugin = Stella.getInstance();
        file = new File(plugin.getDataFolder(), "names.json");
        load();
        seedOnline();
        flushTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                plugin, NameCache::flush, FLUSH_INTERVAL_TICKS, FLUSH_INTERVAL_TICKS);
    }

    public static void reload() {
        load();
        seedOnline();
    }

    public static void shutdown() {
        if (flushTask != null) flushTask.cancel();
        flush(); // final synchronous write
    }

    private static void seedOnline() {
        for (Player p : Bukkit.getOnlinePlayers()) record(p.getUniqueId(), p.getName());
    }

    public static void record(UUID uuid, String name) {
        if (uuid == null || name == null || name.isBlank()) return;
        synchronized (LOCK) {
            String previous = byUuid.put(uuid, name);
            if (name.equals(previous)) return;
            if (previous != null) byName.remove(previous.toLowerCase(), uuid);
            byName.put(name.toLowerCase(), uuid);
            dirty = true;
        }
    }

    public static String getName(UUID uuid) {
        if (uuid == null) return null;
        synchronized (LOCK) {
            String name = byUuid.get(uuid);
            if (name != null) return name;
        }
        String looked = Bukkit.getOfflinePlayer(uuid).getName();
        if (looked != null) record(uuid, looked);
        return looked;
    }

    public static String getNameOrUnknown(UUID uuid) {
        String name = getName(uuid);
        return name != null ? name : "Unknown";
    }

    public static UUID resolveUuid(String name) {
        if (name == null || name.isBlank()) return null;

        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            record(online.getUniqueId(), online.getName());
            return online.getUniqueId();
        }

        synchronized (LOCK) {
            UUID cached = byName.get(name.toLowerCase());
            if (cached != null) return cached;
        }

        for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
            if (name.equalsIgnoreCase(offline.getName())) {
                record(offline.getUniqueId(), offline.getName());
                return offline.getUniqueId();
            }
        }
        return null;
    }

    private static void load() {
        try {
            synchronized (LOCK) {
                byUuid.clear();
                byName.clear();
            }
            if (!file.exists()) {
                synchronized (LOCK) { dirty = true; }
                return;
            }

            Map<String, String> data;
            try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                data = GSON.fromJson(reader, MAP_TYPE);
            }

            if (data != null) {
                synchronized (LOCK) {
                    for (Map.Entry<String, String> entry : data.entrySet()) {
                        String name = entry.getValue();
                        if (name == null) continue;
                        try {
                            UUID uuid = UUID.fromString(entry.getKey());
                            byUuid.put(uuid, name);
                            byName.put(name.toLowerCase(), uuid);
                        } catch (IllegalArgumentException ex) {
                            plugin.getLogger().warning("Invalid UUID '" + entry.getKey() + "' in names.json, skipping.");
                        }
                    }
                }
            }
            plugin.getLogger().info("names.json loaded (" + byUuid.size() + " name(s)).");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load names.json, keeping last valid state: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Snapshots under lock, then writes outside it. Re-marks dirty if the write fails.
    private static void flush() {
        Map<String, String> snapshot;
        synchronized (LOCK) {
            if (!dirty) return;
            snapshot = new HashMap<>();
            for (Map.Entry<UUID, String> entry : byUuid.entrySet()) {
                snapshot.put(entry.getKey().toString(), entry.getValue());
            }
            dirty = false;
        }

        try {
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();
            try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                GSON.toJson(snapshot, writer);
            }
        } catch (IOException e) {
            synchronized (LOCK) { dirty = true; }
            plugin.getLogger().severe("Failed to save names.json: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
