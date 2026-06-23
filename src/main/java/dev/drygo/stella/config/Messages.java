package dev.drygo.stella.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.drygo.stella.Stella;
import dev.drygo.stella.util.TextUtils;
import net.minecraft.text.MutableText;

import java.io.InputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.StringJoiner;

// Dotted keys index a nested tree; a string-array value joins with newlines.
public final class Messages {

    private static final String BUNDLED = "/messages.json";

    private static JsonObject root = new JsonObject();
    private static String prefix = "";

    private Messages() {}

    public static void load(Path dataDir) {
        Path file = dataDir.resolve("messages.json");
        try {
            if (!Files.exists(file)) copyDefault(file);
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                root = JsonParser.parseReader(reader).getAsJsonObject();
            }
            prefix = rawString("prefix", "");
            Stella.LOGGER.info("messages.json loaded.");
        } catch (Exception e) {
            Stella.LOGGER.error("Failed to load messages.json, using built-in defaults: {}", e.getMessage());
            loadBundledIntoMemory();
        }
    }

    public static String prefix() {
        return prefix;
    }

    // placeholders are key,value,... pairs; %prefix% is always substituted.
    public static MutableText text(String path, String... placeholders) {
        String raw = rawString(path, null);
        if (raw == null) {
            Stella.LOGGER.warn("Missing message: {}", path);
            return TextUtils.parse("&cMessage not found: " + path);
        }
        raw = raw.replace("%prefix%", prefix);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            raw = raw.replace(placeholders[i], placeholders[i + 1]);
        }
        return TextUtils.parse(raw);
    }

    public static String rawString(String path, String def) {
        JsonElement element = navigate(path);
        if (element == null) return def;
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            StringJoiner joiner = new StringJoiner("\n");
            for (JsonElement line : array) joiner.add(line.getAsString());
            return joiner.toString();
        }
        return element.getAsString();
    }

    private static JsonElement navigate(String path) {
        String[] parts = path.split("\\.");
        JsonObject current = root;
        for (int i = 0; i < parts.length; i++) {
            if (current == null) return null;
            JsonElement next = current.get(parts[i]);
            if (next == null) return null;
            if (i == parts.length - 1) return next;
            current = next.isJsonObject() ? next.getAsJsonObject() : null;
        }
        return null;
    }

    private static void copyDefault(Path target) throws Exception {
        try (InputStream in = Messages.class.getResourceAsStream(BUNDLED)) {
            if (in == null) throw new IllegalStateException("bundled messages.json not found on classpath");
            byte[] bytes = in.readAllBytes();
            try (Writer writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
                writer.write(new String(bytes, StandardCharsets.UTF_8));
            }
        }
        Stella.LOGGER.info("messages.json created with defaults.");
    }

    private static void loadBundledIntoMemory() {
        try (InputStream in = Messages.class.getResourceAsStream(BUNDLED)) {
            if (in == null) return;
            root = JsonParser.parseReader(new java.io.InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            prefix = rawString("prefix", "");
        } catch (Exception ignored) {
            // Leave root empty; text() will emit "Message not found" warnings.
        }
    }
}
