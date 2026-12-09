package com.ultratab.commands;

import com.ultratab.UltraTAB;
import com.ultratab.gui.AdminGUI;
import com.ultratab.gui.ManagementGUI;
import com.ultratab.leaderboard.LeaderboardService;
import com.ultratab.analytics.AnalyticsService;
import org.bukkit.Statistic;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Locale;

public final class UltraTabCommand implements CommandExecutor {
    private final UltraTAB plugin;
    public UltraTabCommand(UltraTAB plugin) { this.plugin = plugin; }
    private void msg(CommandSender sender, String message) { sender.sendMessage(plugin.color("&6[UltraTAB] &f" + message)); }
    private boolean admin(CommandSender sender) {
        if (sender.hasPermission("ultratab.admin")) return true;
        msg(sender, "&cNo permission."); return false;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            msg(sender, "&e/ultratab gui | reload | debug | leaderboard <type> | /tb ldr spawn here|<x> <y> <z> | groupcreate <name> | group <...> | user <player> ...");
            return true;
        }
        if (args[0].equalsIgnoreCase("gui")) {
            if (!admin(sender)) return true;
            if (!(sender instanceof Player player)) { msg(sender, "&cOnly players can open the GUI."); return true; }
            new AdminGUI(plugin).open(player); return true;
        }
        if (args[0].equalsIgnoreCase("bossbar")) {
            if (!admin(sender)) return true;
            if (!(sender instanceof Player player)) { msg(sender, "&cOnly players can open the editor."); return true; }
            new ManagementGUI(plugin).openBossbarEditor(player); return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (admin(sender)) { plugin.reloadAll(); msg(sender, "&aReloaded."); }
            return true;
        }
        if (args[0].equalsIgnoreCase("validate")) {
            if (!admin(sender)) return true;
            validate(sender); return true;
        }
        if (args[0].equalsIgnoreCase("debug")) {
            if (!admin(sender)) return true;
            AnalyticsService stats = new AnalyticsService();
            msg(sender, "&eOnline: &f" + stats.online() + " &eTPS: &f" + String.format(Locale.US, "%.2f", stats.tps()));
            msg(sender, "&eMemory: &f" + stats.usedMemoryMb() + "/" + stats.maxMemoryMb() + " MB &eUptime: &f" + stats.uptimeSeconds() + "s");
            msg(sender, "&eWorlds: &f" + stats.worldCount() + " &eLoaded chunks: &f" + stats.loadedChunks());
            return true;
        }
        if (args[0].equalsIgnoreCase("ldr")) {
            if (!admin(sender)) return true;
            if (args.length < 2 || !args[1].equalsIgnoreCase("spawn")) {
                msg(sender, "&c/tb ldr spawn here | /tb ldr spawn <x> <y> <z> | /tb ldr spawn <world> <x> <y> <z>");
                return true;
            }
            boolean success = false;
            if (args.length == 3 && args[2].equalsIgnoreCase("here")) {
                if (!(sender instanceof Player player)) {
                    msg(sender, "&cConsole ke liye coordinates aur world name use karein.");
                    return true;
                }
                success = plugin.leaderboardHolograms().spawn(player);
            } else if (args.length == 3 && args[2].contains(",")) {
                try {
                    String[] coordinates = args[2].split(",");
                    if (coordinates.length != 3) throw new NumberFormatException();
                    if (!(sender instanceof Player player)) {
                        msg(sender, "&cConsole ke liye /tb ldr spawn <world> <x> <y> <z> use karein.");
                        return true;
                    }
                    success = plugin.leaderboardHolograms().spawn(player.getWorld(),
                            Double.parseDouble(coordinates[0]), Double.parseDouble(coordinates[1]), Double.parseDouble(coordinates[2]));
                } catch (NumberFormatException ex) {
                    msg(sender, "&cCoordinates x,y,z format me dein.");
                    return true;
                }
            } else if (args.length == 5 || args.length == 6) {
                try {
                    org.bukkit.World world;
                    int offset;
                    if (args.length == 5) {
                        if (!(sender instanceof Player player)) {
                            msg(sender, "&cConsole ke liye /tb ldr spawn <world> <x> <y> <z> use karein.");
                            return true;
                        }
                        world = player.getWorld();
                        offset = 2;
                    } else {
                        world = Bukkit.getWorld(args[2]);
                        offset = 3;
                    }
                    if (world == null) { msg(sender, "&cWorld not found."); return true; }
                    double x = Double.parseDouble(args[offset]);
                    double y = Double.parseDouble(args[offset + 1]);
                    double z = Double.parseDouble(args[offset + 2]);
                    success = plugin.leaderboardHolograms().spawn(world, x, y, z);
                } catch (NumberFormatException ex) {
                    msg(sender, "&cCoordinates numbers hone chahiye: x y z");
                    return true;
                }
            } else {
                msg(sender, "&cUse /tb ldr spawn here or /tb ldr spawn <x> <y> <z>.");
                return true;
            }
            msg(sender, success ? "&aReady-made all-in-one leaderboard hologram spawned!" : "&cHologram spawn nahi hua. Check holograms.enabled in leaderboard.yml.");
            return true;
        }
        if (args[0].equalsIgnoreCase("leaderboard")) {
            if (!admin(sender)) return true;
            if (args.length >= 2 && args[1].equalsIgnoreCase("gui")) {
                if (!(sender instanceof Player player)) { msg(sender, "&cOnly players can open the GUI."); return true; }
                new ManagementGUI(plugin).openLeaderboard(player); return true;
            }
            if (args.length < 2) { msg(sender, "&c/ultratab leaderboard <kills|deaths|mob-kills|playtime|gui>"); return true; }
            Statistic stat = switch (args[1].toLowerCase(Locale.ROOT)) {
                case "kills" -> Statistic.PLAYER_KILLS;
                case "deaths" -> Statistic.DEATHS;
                case "mob-kills" -> Statistic.MOB_KILLS;
                case "playtime" -> Statistic.PLAY_ONE_MINUTE;
                default -> null;
            };
            if (stat == null) { msg(sender, "&cUnknown leaderboard type."); return true; }
            msg(sender, "&6Top " + args[1] + ":");
            int place = 1;
            for (LeaderboardService.Entry entry : new LeaderboardService().top(stat, 10))
                msg(sender, "&e" + place++ + ". &f" + entry.player() + " &7- &a" + entry.value());
            return true;
        }
        if (args[0].equalsIgnoreCase("groupcreate") && args.length >= 2) {
            if (admin(sender)) msg(sender, plugin.permissions().createGroup(args[1]) ? "&aGroup created." : "&cInvalid name or group already exists.");
            return true;
        }
        if (args[0].equalsIgnoreCase("chat")) return chat(sender, args);
        if (args[0].equalsIgnoreCase("group")) return group(sender, args);
        if (args[0].equalsIgnoreCase("user")) return user(sender, args);
        msg(sender, "&cUnknown command. Use /ultratab help."); return true;
    }



    private void validate(CommandSender sender) {
        List<String> issues = new ArrayList<>();
        for (String file : List.of("config.yml", "animations.yml", "bossbar.yml", "titles.yml",
                "tablist.yml", "chat.yml", "actionbar.yml", "scoreboard.yml")) {
            File target = new File(plugin.getDataFolder(), file);
            if (!target.isFile()) issues.add("&cMissing file: &f" + file);
            else {
                YamlConfiguration.loadConfiguration(target);
            }
        }
        YamlConfiguration boss = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "bossbar.yml"));
        var bars = boss.getConfigurationSection("bars");
        if (bars != null) for (String key : bars.getKeys(false)) {
            String path = "bars." + key;
            try { BarColor.valueOf(boss.getString(path + ".color", "YELLOW").toUpperCase(Locale.ROOT)); }
            catch (IllegalArgumentException ex) { issues.add("&cBossBar " + key + ": invalid color."); }
            try { BarStyle.valueOf(boss.getString(path + ".style", "SOLID").toUpperCase(Locale.ROOT)); }
            catch (IllegalArgumentException ex) { issues.add("&cBossBar " + key + ": invalid style."); }
            double progress = boss.getDouble(path + ".progress", 1.0);
            if (progress < 0.0 || progress > 1.0) issues.add("&cBossBar " + key + ": progress must be 0.0-1.0.");
        }
        YamlConfiguration animations = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "animations.yml"));
        var animationSection = animations.getConfigurationSection("animations");
        if (animationSection != null) for (String key : animationSection.getKeys(false))
            if (animations.getStringList("animations." + key + ".frames").isEmpty())
                issues.add("&cAnimation " + key + ": no frames configured.");
        int lineCount = plugin.getConfig().getStringList("displays.scoreboard.lines").size();
        if (lineCount > 15) issues.add("&eScoreboard has " + lineCount + " lines; Minecraft sidebar displays at most 15.");
        if (issues.isEmpty()) {
            msg(sender, "&aValidation completed: no known configuration issues found.");
            return;
        }
        msg(sender, "&eValidation found " + issues.size() + " issue(s):");
        for (String issue : issues) msg(sender, issue);
    }

    private boolean chat(CommandSender sender, String[] args) {
        if (!admin(sender)) return true;
        if (args.length < 4 || !args[1].equalsIgnoreCase("color")) {
            msg(sender, "&c/tb chat color <color> [glowing] <player>");
            return true;
        }
        String color = args[2];
        boolean glowing = args[3].equalsIgnoreCase("glowing");
        if (glowing && args.length < 5) {
            msg(sender, "&c/tb chat color <color> glowing <player>");
            return true;
        }
        String playerName = glowing ? args[4] : args[3];
        OfflinePlayer target = Bukkit.getOfflinePlayer(playerName);
        if (target.getName() == null) {
            msg(sender, "&cPlayer not found. They must have joined this server before.");
            return true;
        }
        if (!plugin.chatStyles().set(target, color, glowing)) {
            msg(sender, "&cInvalid color or could not save the chat style.");
            return true;
        }
        msg(sender, "&aChat style set for &f" + target.getName() + "&a: &f" + color
                + (glowing ? " &6+ glowing-style" : ""));
        return true;
    }

    private boolean group(CommandSender sender, String[] args) {
        if (!admin(sender)) return true;
        var pm = plugin.permissions();
        if (args.length == 2 && args[1].equalsIgnoreCase("list")) { msg(sender, "&eGroups: &f" + pm.groupNames()); return true; }
        if (args.length >= 3 && args[1].equalsIgnoreCase("remove")) {
            msg(sender, pm.removeGroup(args[2]) ? "&aGroup removed." : "&cCannot remove group."); return true;
        }
        if (args.length >= 3 && args[1].equalsIgnoreCase("info")) {
            String g = args[2];
            if (!pm.hasGroup(g)) { msg(sender, "&cUnknown group."); return true; }
            msg(sender, "&ePriority: &f" + pm.getPriority(g) + " &ePrefix: &f" + pm.getPrefixForGroup(g) + " &eSuffix: &f" + pm.getSuffixForGroup(g));
            msg(sender, "&eParents: &f" + pm.parents(g) + " &ePermissions: &f" + pm.permissions(g));
            return true;
        }
        if (args.length >= 4) {
            String group = args[1], type = args[2].toLowerCase(Locale.ROOT), action = args[3].toLowerCase(Locale.ROOT);
            if (!pm.hasGroup(group)) { msg(sender, "&cUnknown group."); return true; }
            if (type.equals("priority") && action.equals("set") && args.length >= 5) {
                try { pm.setPriority(group, Integer.parseInt(args[4])); msg(sender, "&aPriority updated."); }
                catch (NumberFormatException ex) { msg(sender, "&cPriority must be a whole number."); }
                return true;
            }
            if ((type.equals("prefix") || type.equals("suffix")) && action.equals("clear")) {
                pm.setMeta(group, type, ""); msg(sender, "&aCleared."); return true;
            }
            if ((type.equals("prefix") || type.equals("suffix")) && action.equals("set") && args.length >= 6) {
                try {
                    int metaPriority = Integer.parseInt(args[4]);
                    pm.setMeta(group, type, String.join(" ", Arrays.copyOfRange(args, 5, args.length)), metaPriority);
                } catch (NumberFormatException ex) {
                    msg(sender, "&cPrefix/suffix priority must be a whole number."); return true;
                }
                msg(sender, "&a" + type + " updated."); return true;
            }
            if (type.equals("permit")) {
                if (action.equals("list")) { msg(sender, "&ePermissions: &f" + pm.permissions(group)); return true; }
                if (args.length >= 5 && (action.equals("give") || action.equals("remove"))) {
                    pm.permission(group, args[4], action.equals("give")); msg(sender, "&aPermission updated."); return true;
                }
            }
            if (type.equals("pt")) {
                if (action.equals("list")) { msg(sender, "&eParents: &f" + pm.parents(group)); return true; }
                if (args.length >= 5 && action.equals("set")) { msg(sender, pm.setParent(group, args[4]) ? "&aParent added." : "&cInvalid parent or inheritance cycle."); return true; }
                if (args.length >= 5 && action.equals("remove")) { msg(sender, pm.removeParent(group, args[4]) ? "&aParent removed." : "&cParent not found."); return true; }
            }
        }
        msg(sender, "&c/tb group <name> <prefix|suffix|priority|permit|pt> <set|clear|give|remove|list> ...");
        return true;
    }

    private boolean user(CommandSender sender, String[] args) {
        if (!admin(sender)) return true;
        if (args.length < 3) { msg(sender, "&c/tb user <player> <pt|permit> ..."); return true; }
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        var pm = plugin.permissions();
        String section = args[2].toLowerCase(Locale.ROOT);
        if (section.equals("pt")) {
            if (args.length < 4) { msg(sender, "&c/tb user <player> pt <set|remove|list> [group]"); return true; }
            String action = args[3].toLowerCase(Locale.ROOT);
            if (action.equals("list")) { msg(sender, "&eParents: &f" + pm.userParents(target.getUniqueId())); return true; }
            if (args.length < 5) { msg(sender, "&cSpecify group."); return true; }
            if (action.equals("set")) msg(sender, pm.setUserParent(target.getUniqueId(), args[4]) ? "&aGroup assigned." : "&cUnknown group.");
            else if (action.equals("remove")) msg(sender, pm.removeUserParent(target.getUniqueId(), args[4]) ? "&aGroup removed." : "&cGroup not assigned.");
            else msg(sender, "&cUse set, remove or list.");
            return true;
        }
        if (section.equals("permit")) {
            if (args.length < 4) { msg(sender, "&c/tb user <player> permit <give|remove|list> [permission]"); return true; }
            String action = args[3].toLowerCase(Locale.ROOT);
            if (action.equals("list")) { msg(sender, "&eUser permissions: &f" + pm.userPermissions(target.getUniqueId())); return true; }
            if (args.length < 5 || !(action.equals("give") || action.equals("remove"))) {
                msg(sender, "&cUse give, remove or list with a permission node."); return true;
            }
            pm.setUserPermission(target.getUniqueId(), args[4], action.equals("give"));
            msg(sender, "&aUser permission updated."); return true;
        }
        msg(sender, "&cUnknown user subcommand."); return true;
    }
}
