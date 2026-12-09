package com.ultratab;

import com.ultratab.animation.AnimationEngine;
import com.ultratab.commands.UltraTabCommand;
import com.ultratab.commands.SpawnCommand;
import com.ultratab.gui.AdminGUI;
import com.ultratab.nametags.NametagManager;
import com.ultratab.leaderboard.LeaderboardHologramManager;
import com.ultratab.permissions.PermissionManager;
import com.ultratab.placeholders.PlaceholderEngine;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;
import java.io.File;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class UltraTAB extends JavaPlugin {
    private PermissionManager permissions;
    private NametagManager nametags;
    private LeaderboardHologramManager leaderboardHolograms;
    private AnimationEngine animations;
    private PlaceholderEngine placeholders;
    private SpawnManager spawnManager;
    private PlayerChatStyleManager chatStyles;
    private YamlConfiguration animationsConfig;
    private YamlConfiguration tabConfig;
    private YamlConfiguration actionbarConfig, chatConfig, titlesConfig, bossbarConfig, scoreboardConfig;
    private final Map<UUID, Map<String, BossBar>> profileBars = new ConcurrentHashMap<>();
    private final Map<UUID, BossBar> bars = new ConcurrentHashMap<>();

    @Override public void onEnable() {
        saveDefaultConfig();
        for (String file : List.of("groups.yml", "users.yml", "animations.yml", "scoreboard.yml",
                "tablist.yml", "bossbar.yml", "objectives.yml", "leaderboard.yml", "nametags.yml",
                "messages.yml", "worlds.yml", "placeholders.yml", "titles.yml", "discord.yml", "images.yml", "resource-pack.yml", "themes.yml", "actionbar.yml", "chat.yml")) saveIfMissing(file);
        animationsConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "animations.yml"));
        tabConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "tablist.yml"));
        loadFeatureConfigs();
        permissions = new PermissionManager(this);
        nametags = new NametagManager(this);
        leaderboardHolograms = new LeaderboardHologramManager(this);
        leaderboardHolograms.start();
        permissions.load();
        spawnManager = new SpawnManager(this);
        chatStyles = new PlayerChatStyleManager(this);
        animations = new AnimationEngine(this);
        placeholders = new PlaceholderEngine(this);
        UltraTabCommand executor = new UltraTabCommand(this);
        Objects.requireNonNull(getCommand("tb")).setExecutor(executor);
        Objects.requireNonNull(getCommand("ultratab")).setExecutor(executor);
        SpawnCommand spawnCommand = new SpawnCommand(this);
        Objects.requireNonNull(getCommand("spawn")).setExecutor(spawnCommand);
        Objects.requireNonNull(getCommand("setspawn")).setExecutor(spawnCommand);
        getServer().getPluginManager().registerEvents(new DisplayListener(this), this);
        getServer().getPluginManager().registerEvents(new AdminGUI(this), this);
        getServer().getPluginManager().registerEvents(new com.ultratab.gui.ManagementGUI(this), this);
        long period = Math.max(10, getConfig().getLong("settings.update-interval-ticks", 20));
        getServer().getScheduler().runTaskTimer(this, this::refreshDisplays, 1L, period);
        getLogger().info("UltraTAB enabled (Paper 1.21.11 / Java 25 target).");
    }

    private void saveIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) saveResource(name, false);
    }

    @Override public void onDisable() {
        if (permissions != null) permissions.save();
        bars.values().forEach(BossBar::removeAll);
        profileBars.values().forEach(map -> map.values().forEach(BossBar::removeAll));
    }

    public PermissionManager permissions() { return permissions; }
    public LeaderboardHologramManager leaderboardHolograms() { return leaderboardHolograms; }
    public SpawnManager spawnManager() { return spawnManager; }
    public PlayerChatStyleManager chatStyles() { return chatStyles; }
    public YamlConfiguration animationsConfig() { return animationsConfig; }
    public YamlConfiguration titlesConfig() { return titlesConfig; }
    private void loadFeatureConfigs() {
        actionbarConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "actionbar.yml"));
        chatConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "chat.yml"));
        titlesConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "titles.yml"));
        bossbarConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "bossbar.yml"));
        scoreboardConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "scoreboard.yml"));
    }
    public String chatFormat(Player player) {
        if (chatConfig == null || !chatConfig.getBoolean("chat.enabled", true)) return null;
        String group = permissions.getPrimaryGroup(player.getUniqueId());
        String world = player.getWorld().getName();
        String format = chatConfig.getString("chat.per-world." + world,
            chatConfig.getString("chat.group-formats." + group, chatConfig.getString("chat.format", "%player_name%: %message%")));
        return parse(player, format);
    }
    private String actionbarMessage(Player player) {
        if (actionbarConfig == null || !actionbarConfig.getBoolean("actionbar.enabled", false)) return null;
        String group = permissions.getPrimaryGroup(player.getUniqueId());
        String world = player.getWorld().getName();
        String selected = null;
        var section = actionbarConfig.getConfigurationSection("actionbar.profiles");
        if (section != null) for (String key : section.getKeys(false)) {
            String base = "actionbar.profiles." + key;
            List<String> worlds = actionbarConfig.getStringList(base + ".worlds");
            List<String> groups = actionbarConfig.getStringList(base + ".groups");
            if ((worlds.isEmpty() || worlds.contains(world)) && (groups.isEmpty() || groups.contains(group)))
                selected = actionbarConfig.getString(base + ".message");
        }
        if (selected == null) selected = actionbarConfig.getString("actionbar.default.message", "");
        return parse(player, selected);
    }
    public String color(String input) { return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input); }

    public String parse(Player player, String input) {
        if (input == null) return "";
        String expanded = placeholders == null ? input : placeholders.apply(player, input);
        if (animations != null) expanded = animations.render(expanded);
        return color(expanded);
    }


    private net.kyori.adventure.text.Component tabTextLines(Player player, String part) {
        String selectedPath = null;
        var profiles = tabConfig == null ? null : tabConfig.getConfigurationSection("profiles");
        if (profiles != null) {
            String group = permissions.getPrimaryGroup(player.getUniqueId());
            String world = player.getWorld().getName();
            for (String key : profiles.getKeys(false)) {
                String base = "profiles." + key;
                List<String> worlds = tabConfig.getStringList(base + ".worlds");
                List<String> groups = tabConfig.getStringList(base + ".groups");
                if ((worlds.isEmpty() || worlds.contains(world)) && (groups.isEmpty() || groups.contains(group))
                        && tabConfig.isList(base + "." + part)) { selectedPath = base + "." + part; break; }
            }
        }
        List<String> lines;
        if (selectedPath != null) lines = tabConfig.getStringList(selectedPath);
        else if (tabConfig != null && !tabConfig.getStringList(part).isEmpty()) lines = tabConfig.getStringList(part);
        else lines = getConfig().getStringList("displays.tab." + part);
        return net.kyori.adventure.text.Component.text(String.join("\n",
                lines.stream().map(line -> parse(player, line)).toList()));
    }

    private net.kyori.adventure.text.Component textLines(Player player, String path) {
        return net.kyori.adventure.text.Component.text(String.join("\n",
                getConfig().getStringList(path).stream().map(line -> parse(player, line)).toList()));
    }

    public void refreshDisplays() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (getConfig().getBoolean("displays.tab.enabled", true)) {
                player.sendPlayerListHeaderAndFooter(tabTextLines(player, "header"),
                        tabTextLines(player, "footer"));
                String icon = "";
                if (tabConfig != null && tabConfig.getBoolean("icons.enabled", false)) {
                    icon = tabConfig.getString("icons.rank-icons." + permissions.getPrimaryGroup(player.getUniqueId()),
                            tabConfig.getString("icons.default", ""));
                }
                player.setPlayerListName(parse(player, icon + "%ultratab_prefix%%player_name%%ultratab_suffix%"));
            }
            if (getConfig().getBoolean("displays.scoreboard.enabled", true)) updateScoreboard(player);
            updateBossBar(player);
            String actionbar = actionbarMessage(player);
            if (actionbar != null && !actionbar.isBlank())
                player.sendActionBar(net.kyori.adventure.text.Component.text(actionbar));
        }
        if (nametags != null) nametags.refresh();
    }

    private void updateScoreboard(Player player) {
        String group = permissions.getPrimaryGroup(player.getUniqueId());
        String world = player.getWorld().getName();
        String selected = null;
        int selectedPriority = Integer.MIN_VALUE;
        var profiles = scoreboardConfig == null ? null : scoreboardConfig.getConfigurationSection("profiles");
        if (profiles != null) for (String key : profiles.getKeys(false)) {
            String path = "profiles." + key;
            if (!scoreboardConfig.getBoolean(path + ".enabled", true)) continue;
            List<String> worlds = scoreboardConfig.getStringList(path + ".worlds");
            List<String> groups = scoreboardConfig.getStringList(path + ".groups");
            String permission = scoreboardConfig.getString(path + ".permission", "");
            if (!worlds.isEmpty() && !worlds.contains(world)) continue;
            if (!groups.isEmpty() && !groups.contains(group)) continue;
            if (permission != null && !permission.isBlank() && !player.hasPermission(permission)) continue;
            int priority = scoreboardConfig.getInt(path + ".priority", 0);
            if (selected == null || priority > selectedPriority) {
                selected = path;
                selectedPriority = priority;
            }
        }
        String title = selected == null
                ? getConfig().getString("displays.scoreboard.title", "&6SERVER")
                : scoreboardConfig.getString(selected + ".title", "&6SERVER");
        List<String> lines = selected == null
                ? getConfig().getStringList("displays.scoreboard.lines")
                : scoreboardConfig.getStringList(selected + ".lines");
        Scoreboard board = player.getScoreboard();
        Objective objective = board.getObjective("ultratab");
        if (objective == null) {
            board = Bukkit.getScoreboardManager().getNewScoreboard();
            objective = board.registerNewObjective("ultratab", Criteria.DUMMY,
                    net.kyori.adventure.text.Component.text(parse(player, title)));
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            player.setScoreboard(board);
        } else {
            objective.displayName(net.kyori.adventure.text.Component.text(parse(player, title)));
            for (String entry : new HashSet<>(board.getEntries())) board.resetScores(entry);
        }
        
        int score = Math.min(15, lines.size());
        for (String line : lines) {
            if (score <= 0) break;
            String rendered = parse(player, line);
            if (rendered.length() > 40) rendered = rendered.substring(0, 40);
            objective.getScore(rendered + ChatColor.values()[score % ChatColor.values().length] + ChatColor.RESET).setScore(score--);
        }
    }

    private void updateBossBar(Player player) {
        if (!getConfig().getBoolean("displays.bossbar.enabled", false)) {
            BossBar old = bars.remove(player.getUniqueId());
            if (old != null) old.removePlayer(player);
        } else {
            BossBar bar = bars.computeIfAbsent(player.getUniqueId(), id -> {
                BarColor color;
                BarStyle style;
                try { color = BarColor.valueOf(getConfig().getString("displays.bossbar.color", "YELLOW").toUpperCase(Locale.ROOT)); }
                catch (IllegalArgumentException ex) { color = BarColor.YELLOW; }
                try { style = BarStyle.valueOf(getConfig().getString("displays.bossbar.style", "SOLID").toUpperCase(Locale.ROOT)); }
                catch (IllegalArgumentException ex) { style = BarStyle.SOLID; }
                return Bukkit.createBossBar("", color, style);
            });
            bar.setTitle(parse(player, getConfig().getString("displays.bossbar.title", "")));
            bar.setProgress(Math.max(0.0, Math.min(1.0, getConfig().getDouble("displays.bossbar.progress", 1.0))));
            if (!bar.getPlayers().contains(player)) bar.addPlayer(player);
        }

        Map<String, BossBar> active = profileBars.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>());
        Set<String> wanted = new HashSet<>();
        var section = bossbarConfig == null ? null : bossbarConfig.getConfigurationSection("bars");
        if (section != null) for (String key : section.getKeys(false)) {
            String path = "bars." + key;
            if (!bossbarConfig.getBoolean(path + ".enabled", false)) continue;
            String permission = bossbarConfig.getString(path + ".permission", "");
            if (permission != null && !permission.isBlank() && !player.hasPermission(permission)) continue;
            List<String> worlds = bossbarConfig.getStringList(path + ".worlds");
            if (!worlds.isEmpty() && !worlds.contains(player.getWorld().getName())) continue;
            wanted.add(key);
            BossBar profile = active.computeIfAbsent(key, ignored -> {
                BarColor color;
                BarStyle style;
                try { color = BarColor.valueOf(bossbarConfig.getString(path + ".color", "YELLOW").toUpperCase(Locale.ROOT)); }
                catch (IllegalArgumentException ex) { color = BarColor.YELLOW; }
                try { style = BarStyle.valueOf(bossbarConfig.getString(path + ".style", "SOLID").toUpperCase(Locale.ROOT)); }
                catch (IllegalArgumentException ex) { style = BarStyle.SOLID; }
                return Bukkit.createBossBar("", color, style);
            });
            profile.setTitle(parse(player, bossbarConfig.getString(path + ".title", key)));
            profile.setProgress(Math.max(0.0, Math.min(1.0, bossbarConfig.getDouble(path + ".progress", 1.0))));
            if (!profile.getPlayers().contains(player)) profile.addPlayer(player);
        }
        for (String key : new HashSet<>(active.keySet())) {
            if (!wanted.contains(key)) {
                BossBar removed = active.remove(key);
                if (removed != null) removed.removePlayer(player);
            }
        }
        if (active.isEmpty()) profileBars.remove(player.getUniqueId());
    }

    public void setActionbarEnabled(boolean enabled) {
        if (actionbarConfig == null) actionbarConfig = new YamlConfiguration();
        actionbarConfig.set("actionbar.enabled", enabled);
        try { actionbarConfig.save(new File(getDataFolder(), "actionbar.yml")); } catch (java.io.IOException ex) { getLogger().warning("Could not save actionbar.yml: " + ex.getMessage()); }
    }

    public void removePlayerBars(Player player) {
        UUID id = player.getUniqueId();
        BossBar legacy = bars.remove(id);
        if (legacy != null) legacy.removePlayer(player);
        Map<String, BossBar> active = profileBars.remove(id);
        if (active != null) active.values().forEach(bar -> bar.removePlayer(player));
    }

    public void reloadAll() {
        reloadConfig();
        animationsConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "animations.yml"));
        tabConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "tablist.yml"));
        loadFeatureConfigs();
        permissions.load();
        for (Map<String, BossBar> map : profileBars.values()) map.values().forEach(BossBar::removeAll);
        profileBars.clear();
        refreshDisplays();
    }
}
