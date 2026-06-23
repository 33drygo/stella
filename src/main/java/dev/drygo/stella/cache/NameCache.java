package dev.drygo.stella.cache;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.GameProfile;
import dev.drygo.stella.Stella;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.UserCache;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

// Falls back to the server's UserCache so offline members keep a readable name.
public final class NameCache {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

    private static final Object LOCK = new Object();
    private static final Map<UUID, String> byUuid = new HashMap<>();
    private static final Map<String, UUID> byName = new HashMap<>(); // key: lowercase name

    private static Path file;
    private static boolean dirty;

    private NameCache() {}

    public static void init(Path dataDir) {
        file = dataDir.resolve("names.json");
        load();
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
        UserCache cache = userCache();
        if (cache != null) {
            Optional<GameProfile> profile = cache.getByUuid(uuid);
            if (profile.isPresent() && profile.get().getName() != null) {
                record(uuid, profile.get().getName());
                return profile.get().getName();
            }
        }
        return null;
    }

    public static String getNameOrUnknown(UUID uuid) {
        String name = getName(uuid);
        return name != null ? name : "Unknown";
    }

    public static UUID resolveUuid(String name) {
        if (name == null || name.isBlank()) return null;

        ServerPlayerEntity online = onlinePlayer(name);
        if (online != null) {
            record(online.getUuid(), online.getGameProfile().getName());
            return online.getUuid();
        }

        synchronized (LOCK) {
            UUID cached = byName.get(name.toLowerCase());
            if (cached != null) return cached;
        }

        UserCache cache = userCache();
        if (cache != null) {
            Optional<GameProfile> profile = cache.findByName(name);
            if (profile.isPresent()) {
                record(profile.get().getId(), profile.get().getName());
                return profile.get().getId();
            }
        }
        return null;
    }

    public static Set<UUID> knownUuids() {
        synchronized (LOCK) {
            return new java.util.LinkedHashSet<>(byUuid.keySet());
        }
    }

    public static void seedOnline() {
        MinecraftServer server = Stella.getServer();
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            record(player.getUuid(), player.getGameProfile().getName());
        }
    }

    public static void shutdown() {
        save();
    }

    private static ServerPlayerEntity onlinePlayer(String name) {
        MinecraftServer server = Stella.getServer();
        if (server == null) return null;
        PlayerManager manager = server.getPlayerManager();
        return manager != null ? manager.getPlayer(name) : null;
    }

    private static UserCache userCache() {
        MinecraftServer server = Stella.getServer();
        return server != null ? server.getUserCache() : null;
    }

    private static void load() {
        synchronized (LOCK) {
            byUuid.clear();
            byName.clear();
        }
        if (file == null || !Files.exists(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, String> data = GSON.fromJson(reader, MAP_TYPE);
            if (data == null) return;
            synchronized (LOCK) {
                for (Map.Entry<String, String> entry : data.entrySet()) {
                    String name = entry.getValue();
                    if (name == null) continue;
                    try {
                        UUID uuid = UUID.fromString(entry.getKey());
                        byUuid.put(uuid, name);
                        byName.put(name.toLowerCase(), uuid);
                    } catch (IllegalArgumentException ex) {
                        Stella.LOGGER.warn("Invalid UUID '{}' in names.json, skipping.", entry.getKey());
                    }
                }
            }
            Stella.LOGGER.info("names.json loaded ({} name(s)).", byUuid.size());
        } catch (Exception e) {
            Stella.LOGGER.error("Failed to load names.json: {}", e.getMessage());
        }
    }

    public static void save() {
        if (file == null) return;
        Map<String, String> snapshot;
        synchronized (LOCK) {
            if (!dirty) return;
            snapshot = new HashMap<>();
            for (Map.Entry<UUID, String> entry : byUuid.entrySet()) {
                snapshot.put(entry.getKey().toString(), entry.getValue());
            }
            dirty = false;
        }
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(snapshot, writer);
        } catch (Exception e) {
            synchronized (LOCK) { dirty = true; }
            Stella.LOGGER.error("Failed to save names.json: {}", e.getMessage());
        }
    }
}
