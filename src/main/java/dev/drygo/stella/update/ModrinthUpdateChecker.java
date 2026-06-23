package dev.drygo.stella.update;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import dev.drygo.stella.Stella;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ModrinthUpdateChecker {

    // Shared Modrinth project with the plugin — filter to Fabric so plugin-only
    // releases don't show up as updates here.
    private static final String API_URL =
            "https://api.modrinth.com/v2/project/ZfGEbkwT/version?loaders=%5B%22fabric%22%5D";

    private ModrinthUpdateChecker() {}

    // Empty when up to date.
    public static Optional<String> latestVersion(String currentVersion) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(API_URL).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setRequestProperty("User-Agent", "33drygo/stella/" + currentVersion);

            JsonArray versions;
            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                versions = JsonParser.parseReader(reader).getAsJsonArray();
            }
            if (versions.isEmpty()) return Optional.empty();

            String latest = versions.get(0).getAsJsonObject().get("version_number").getAsString();
            return latest.equals(currentVersion) ? Optional.empty() : Optional.of(latest);
        } catch (Exception e) {
            Stella.LOGGER.warn("Update check failed: {}", e.getMessage());
            return Optional.empty();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
