package dev.drygo.stella.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import dev.drygo.stella.Stella;
import dev.drygo.stella.utils.ChatUtils;
import org.bukkit.command.CommandSender;

import java.util.List;

@CommandAlias("stella")
@CommandPermission("stella.admin")
public class StellaCommand extends BaseCommand {

    @Default
    @Subcommand("help")
    public void onHelp(CommandSender sender) {
        List<String> lines = List.of(
                "",
                " #A9C8FF&lsτellα #5B86D9∙  #7ea4ed&lᴄᴏᴍᴍᴀɴᴅs",
                " #5B86D9&m                                          &r",
                " #5B86D9∙ #A9C8FF/stella list #C8D0E6- #E5E7EBList all teams",
                " #5B86D9∙ #A9C8FF/stella info team <team> #C8D0E6- #E5E7EBShow a team's details",
                " #5B86D9∙ #A9C8FF/stella info player <player> #C8D0E6- #E5E7EBShow a player's teams",
                " #5B86D9∙ #A9C8FF/stella create <id> [priority] #C8D0E6- #E5E7EBCreate a team",
                " #5B86D9∙ #A9C8FF/stella delete <team> #C8D0E6- #E5E7EBDelete a team — <team> may be @all",
                " #5B86D9∙ #A9C8FF/stella join <team> [target] #C8D0E6- #E5E7EBAdd member(s) — <team> @all · target @all @online @team:<id>",
                " #5B86D9∙ #A9C8FF/stella leave <team> [target] #C8D0E6- #E5E7EBRemove member(s) — <team> @all · target @all @online @team:<id>",
                " #5B86D9∙ #A9C8FF/stella setname <team> <name> #C8D0E6- #E5E7EBSet display name",
                " #5B86D9∙ #A9C8FF/stella setcolor <team> <#hex> #C8D0E6- #E5E7EBSet color",
                " #5B86D9∙ #A9C8FF/stella setpriority <team> <n> #C8D0E6- #E5E7EBSet priority",
                " #5B86D9∙ #A9C8FF/stella reload #C8D0E6- #E5E7EBReload configuration",
                "");

        for (String line : lines) {
            sender.sendMessage(ChatUtils.formatColor(line));
        }
    }

    @Subcommand("reload")
    @CommandPermission("stella.reload")
    public void onReload(CommandSender sender) {
        Stella.reload();
        sender.sendMessage(ChatUtils.getMessage("reload.success", null));
    }
}
