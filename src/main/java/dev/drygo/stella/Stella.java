package dev.drygo.stella;

import co.aikar.commands.PaperCommandManager;
import dev.drygo.stella.cache.NameCache;
import dev.drygo.stella.cache.NameCacheListener;
import dev.drygo.stella.command.CommandMessages;
import dev.drygo.stella.command.StellaCommand;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.hook.HookManager;
import dev.drygo.stella.team.TargetResolver;
import dev.drygo.stella.team.command.TeamCommand;
import dev.drygo.stella.team.manager.TeamManager;
import dev.drygo.stella.update.UpdateManager;
import dev.drygo.stella.update.UpdateNotifyListener;
import dev.drygo.stella.utils.ChatUtils;
import dev.drygo.stella.utils.LogsUtils;
import org.bukkit.plugin.java.JavaPlugin;

public class Stella extends JavaPlugin {
    private static Stella instance;
    private static PaperCommandManager commandManager;

    @Override
    public void onEnable() {
        instance = this;
        ConfigManager.init(this);
        ChatUtils.init(this);
        ConfigManager.reloadAll();

        commandManager = new PaperCommandManager(this);
        CommandMessages.setup();

        registerCommands();
        registerListeners();
        initManagers();

        LogsUtils.sendStartupMessage();
        UpdateManager.check();
    }

    @Override
    public void onDisable() {
        HookManager.shutdown();
        TeamManager.shutdown();
        NameCache.shutdown();
        LogsUtils.sendShutdownMessage();
    }

    private void registerCommands() {
        commandManager.registerCommand(new StellaCommand());
        commandManager.registerCommand(new TeamCommand());
        commandManager.getCommandCompletions().registerCompletion("teams",
                c -> TeamManager.getTeamIds());
        commandManager.getCommandCompletions().registerCompletion("teams_all", c -> {
            java.util.List<String> out = new java.util.ArrayList<>();
            out.add("@all");
            out.addAll(TeamManager.getTeamIds());
            return out;
        });
        commandManager.getCommandCompletions().registerCompletion("targets", c -> {
            java.util.List<String> out = new java.util.ArrayList<>(TargetResolver.completions());
            getServer().getOnlinePlayers().forEach(p -> out.add(p.getName()));
            return out;
        });
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new NameCacheListener(), this);
        getServer().getPluginManager().registerEvents(new UpdateNotifyListener(), this);
    }

    private void initManagers() {
        NameCache.init();
        TeamManager.init();
        HookManager.init();
    }

    public static void reload() {
        ConfigManager.reloadAll();
        CommandMessages.setup();
        NameCache.reload();
        TeamManager.reload();
        HookManager.reload();
    }

    public static Stella getInstance() {
        return instance;
    }
    public static PaperCommandManager getCommandManager() {
        return commandManager;
    }
}
