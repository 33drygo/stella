package dev.drygo.stella.command;

import co.aikar.commands.InvalidCommandArgument;
import co.aikar.commands.MessageKeys;
import co.aikar.commands.MinecraftMessageKeys;
import dev.drygo.stella.Stella;
import dev.drygo.stella.config.ConfigManager;
import dev.drygo.stella.utils.ChatUtils;

import java.util.Locale;

public final class CommandMessages {

    private CommandMessages() {}

    public static void setup() {
        registerMessages();
        registerNumberContexts();
    }

    private static void registerMessages() {
        var locales = Stella.getCommandManager().getLocales();

        locales.addMessage(Locale.ENGLISH, MessageKeys.ERROR_PREFIX, "{message}");

        locales.addMessage(Locale.ENGLISH, MessageKeys.INVALID_SYNTAX, acfMessage("stella.error.syntax"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.PERMISSION_DENIED, acfMessage("stella.error.no_permission"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.NOT_ALLOWED_ON_CONSOLE, acfMessage("stella.error.not_in_game"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.MUST_BE_A_NUMBER, acfMessage("stella.error.invalid_number"));
        locales.addMessage(Locale.ENGLISH, MinecraftMessageKeys.NO_PLAYER_FOUND_SERVER, acfMessage("stella.error.player_not_online"));
        locales.addMessage(Locale.ENGLISH, MessageKeys.UNKNOWN_COMMAND, acfMessage("stella.error.unknown_command"));
    }

    private static void registerNumberContexts() {
        var contexts = Stella.getCommandManager().getCommandContexts();

        contexts.registerContext(float.class,   c -> parseFloat(c.popFirstArg()));
        contexts.registerContext(Float.class,   c -> parseFloat(c.popFirstArg()));
        contexts.registerContext(double.class,  c -> parseDouble(c.popFirstArg()));
        contexts.registerContext(Double.class,  c -> parseDouble(c.popFirstArg()));
        contexts.registerContext(int.class,     c -> parseInt(c.popFirstArg()));
        contexts.registerContext(Integer.class, c -> parseInt(c.popFirstArg()));
        contexts.registerContext(long.class,    c -> parseLong(c.popFirstArg()));
        contexts.registerContext(Long.class,    c -> parseLong(c.popFirstArg()));
    }

    private static float parseFloat(String s) {
        try { return Float.parseFloat(s); } catch (NumberFormatException e) { throw numberError(s); }
    }

    private static double parseDouble(String s) {
        try { return Double.parseDouble(s); } catch (NumberFormatException e) { throw numberError(s); }
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { throw numberError(s); }
    }

    private static long parseLong(String s) {
        try { return Long.parseLong(s); } catch (NumberFormatException e) { throw numberError(s); }
    }

    private static InvalidCommandArgument numberError(String num) {
        return new InvalidCommandArgument(acfMessage("stella.error.invalid_number").replace("{num}", num), false);
    }

    private static String acfMessage(String path) {
        String raw = ConfigManager.getMessageConfig().getString(path, "");
        return ChatUtils.formatColor(raw.replace("%prefix%", ChatUtils.getPrefix()));
    }
}
