package dev.drygo.stella.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.drygo.stella.Stella;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path dataDir;
    private static Path configFile;
    private static StellaConfig config = new StellaConfig();

    private ConfigManager() {}

    public static void init(Path dataDirectory) {
        dataDir = dataDirectory;
        configFile = dataDir.resolve("config.json");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            Stella.LOGGER.error("Could not create data directory {}", dataDir, e);
        }
        reloadAll();
    }

    public static void reloadAll() {
        loadConfig();
        Messages.load(dataDir);
    }

    public static StellaConfig get() {
        return config;
    }

    public static Path dataDir() {
        return dataDir;
    }

    private static void loadConfig() {
        if (!Files.exists(configFile)) {
            config = new StellaConfig();
            save();
            Stella.LOGGER.info("config.json created with defaults.");
            return;
        }
        try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
            StellaConfig loaded = GSON.fromJson(reader, StellaConfig.class);
            config = loaded != null ? loaded : new StellaConfig();
            Stella.LOGGER.info("config.json loaded.");
        } catch (Exception e) {
            Stella.LOGGER.error("Failed to load config.json, using last valid state: {}", e.getMessage());
        }
    }

    public static void save() {
        try (Writer writer = Files.newBufferedWriter(configFile, StandardCharsets.UTF_8)) {
            GSON.toJson(config, writer);
        } catch (IOException e) {
            Stella.LOGGER.error("Failed to save config.json: {}", e.getMessage());
        }
    }
}
