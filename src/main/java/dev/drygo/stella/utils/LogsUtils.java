package dev.drygo.stella.utils;

import dev.drygo.stella.Stella;
import org.bukkit.Bukkit;

import java.util.List;

public class LogsUtils {
    public static void sendStartupMessage() {
        Stella plugin = Stella.getInstance();
        List<String> authors = plugin.getDescription().getAuthors();
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&b&lsτellα #a0ff72plugin enabled!"));
        console.sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", authors)));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
    public static void sendShutdownMessage() {
        Stella plugin = Stella.getInstance();
        List<String> authors = plugin.getDescription().getAuthors();
        var console = Bukkit.getConsoleSender();
        console.sendMessage(ChatUtils.formatColor(" "));
        console.sendMessage(ChatUtils.formatColor("&b&lsτellα #ff7272plugin disabled!"));
        console.sendMessage(ChatUtils.formatColor("#ffe94fVersion: #ffffff" + plugin.getDescription().getVersion()));
        console.sendMessage(ChatUtils.formatColor("#ffe94fDeveloped by: #ffffff" + String.join(", ", authors)));
        console.sendMessage(ChatUtils.formatColor(" "));
    }
}
