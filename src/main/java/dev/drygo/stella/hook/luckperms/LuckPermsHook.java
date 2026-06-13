package dev.drygo.stella.hook.luckperms;

import dev.drygo.stella.Stella;
import dev.drygo.stella.hook.Hook;
import dev.drygo.stella.team.Team;
import dev.drygo.stella.team.manager.TeamManager;
import dev.drygo.stella.utils.SoftDependency;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

// Mirrors team membership to LuckPerms groups using an explicit team->group map from
// config. A player in several mapped teams receives several groups. Only mapped groups
// are touched, so unrelated LuckPerms groups are never altered (Stella -> LP).
public class LuckPermsHook extends Hook {

    private LuckPerms luckPerms;
    private final Map<String, String> teamGroups = new HashMap<>(); // teamId(lower) -> group

    @Override
    public String id() {
        return "luckperms";
    }

    @Override
    public boolean canRegister() {
        return Stella.getInstance().getConfig().getBoolean("hooks.luckperms.enabled", false)
                && SoftDependency.LUCKPERMS.isPresent();
    }

    @Override
    public void enable() {
        luckPerms = LuckPermsProvider.get();
        loadMap();
        for (Player player : Bukkit.getOnlinePlayers()) onMembershipChange(player.getUniqueId());
    }

    private void loadMap() {
        teamGroups.clear();
        ConfigurationSection section = Stella.getInstance().getConfig()
                .getConfigurationSection("hooks.luckperms.team_groups");
        if (section == null) return;
        for (String teamId : section.getKeys(false)) {
            String group = section.getString(teamId);
            if (group != null && !group.isBlank()) {
                teamGroups.put(teamId.toLowerCase(), group);
            }
        }
    }

    @Override
    public void onMembershipChange(UUID uuid) {
        if (luckPerms == null || teamGroups.isEmpty()) return;

        Set<String> memberOf = new HashSet<>();
        for (Team team : TeamManager.getTeamsOf(uuid)) memberOf.add(team.getId());

        luckPerms.getUserManager().modifyUser(uuid, user -> {
            for (Map.Entry<String, String> entry : teamGroups.entrySet()) {
                InheritanceNode node = InheritanceNode.builder(entry.getValue()).build();
                if (memberOf.contains(entry.getKey())) user.data().add(node);
                else user.data().remove(node);
            }
        });
    }
}
