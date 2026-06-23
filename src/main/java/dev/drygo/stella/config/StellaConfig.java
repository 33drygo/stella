package dev.drygo.stella.config;

import java.util.LinkedHashMap;
import java.util.Map;

public class StellaConfig {

    public UpdateChecker updateChecker = new UpdateChecker();
    public Teams teams = new Teams();
    public Hooks hooks = new Hooks();

    public static class UpdateChecker {
        public boolean enabled = true;
        public boolean notifyOps = true;
    }

    public static class Teams {
        public String defaultColor = "#FFFFFF";
        public int defaultPriority = 0;
    }

    public static class Hooks {
        public Scoreboard scoreboard = new Scoreboard();
        public AutoTeam autoTeam = new AutoTeam();
    }

    // teamGroups maps team-id -> scoreboard team name.
    public static class Scoreboard {
        public boolean enabled = false;
        public Map<String, String> teamGroups = new LinkedHashMap<>();
    }

    public static class AutoTeam {
        public boolean enabled = false;
        public String team = "";
        public boolean opBypass = false;
    }
}
