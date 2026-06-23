package dev.drygo.stella.team;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class Team {

    private final String id;
    private int priority;
    private final Set<UUID> members;

    private String displayName;
    private String color;

    public Team(String id, int priority, Set<UUID> members, String displayName, String color) {
        this.id = id;
        this.priority = priority;
        this.members = members != null ? members : new LinkedHashSet<>();
        this.displayName = displayName;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public int getPriority() {
        return priority;
    }

    public Set<UUID> getMembers() {
        return members;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColor() {
        return color;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void addMember(UUID uuid) {
        members.add(uuid);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }
}
