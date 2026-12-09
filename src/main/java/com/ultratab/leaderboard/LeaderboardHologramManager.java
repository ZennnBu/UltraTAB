package com.ultratab.leaderboard;

import com.ultratab.UltraTAB;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Statistic;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LeaderboardHologramManager {
    private final UltraTAB plugin;
    private final File file;
    private YamlConfiguration config;

    public LeaderboardHologramManager(UltraTAB plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "leaderboard.yml");
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void start() {
        long seconds = Math.max(10L, config.getLong("holograms.refresh-seconds", 60L));
        Bukkit.getScheduler().runTaskTimer(plugin, this::refresh, 20L, seconds * 20L);
        Bukkit.getScheduler().runTaskLater(plugin, this::refresh, 40L);
    }

    public boolean spawn(Player player) {
        return spawn(player.getLocation().getWorld(), player.getLocation());
    }

    public boolean spawn(World world, double x, double y, double z) {
        if (world == null || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return false;
        return spawn(world, new Location(world, x, y, z));
    }

    private boolean spawn(World world, Location location) {
        if (!config.getBoolean("holograms.enabled", true)) return false;
        ConfigurationSection section = config.getConfigurationSection("holograms.locations");
        if (section == null) section = config.createSection("holograms.locations");
        String id = "board-" + (System.currentTimeMillis());
        Location at = location.clone();
        TextDisplay display = world.spawn(at, TextDisplay.class, entity -> {
            entity.setBillboard(Display.Billboard.CENTER);
            entity.setSeeThrough(true);
            entity.setShadowed(true);
            entity.setPersistent(true);
            entity.setInvulnerable(true);
            entity.addScoreboardTag("ultratab_leaderboard_" + id);
            entity.setCustomName("UltraTAB Leaderboard");
            entity.setCustomNameVisible(false);
        });
        String path = "holograms.locations." + id;
        config.set(path + ".world", world.getName());
        config.set(path + ".x", at.getX());
        config.set(path + ".y", at.getY());
        config.set(path + ".z", at.getZ());
        config.set(path + ".entity", display.getUniqueId().toString());
        save();
        update(display);
        return true;
    }

    public void refresh() {
        if (!config.getBoolean("holograms.enabled", true)) return;
        ConfigurationSection locations = config.getConfigurationSection("holograms.locations");
        if (locations == null) return;
        for (String id : locations.getKeys(false)) {
            String path = "holograms.locations." + id;
            Entity entity = null;
            String raw = config.getString(path + ".entity", "");
            try {
                if (!raw.isBlank()) entity = Bukkit.getEntity(UUID.fromString(raw));
            } catch (IllegalArgumentException ignored) { }
            if (entity instanceof TextDisplay display && display.isValid()) {
                update(display);
                continue;
            }
            World world = Bukkit.getWorld(config.getString(path + ".world", ""));
            if (world == null) continue;
            double x = config.getDouble(path + ".x");
            double y = config.getDouble(path + ".y");
            double z = config.getDouble(path + ".z");
            int chunkX = ((int) Math.floor(x)) >> 4;
            int chunkZ = ((int) Math.floor(z)) >> 4;
            if (!world.isChunkLoaded(chunkX, chunkZ)) continue;
            String tag = "ultratab_leaderboard_" + id;
            for (Entity chunkEntity : world.getChunkAt(chunkX, chunkZ).getEntities()) {
                if (chunkEntity instanceof TextDisplay candidate && candidate.getScoreboardTags().contains(tag)) {
                    config.set(path + ".entity", candidate.getUniqueId().toString());
                    update(candidate);
                    break;
                }
            }
        }
    }

    private void update(TextDisplay display) {
        display.text(Component.text(render()));
    }

    private String render() {
        StringBuilder out = new StringBuilder();
        String title = config.getString("holograms.title", "&6&lSERVER LEADERBOARDS");
        out.append(color(title)).append("\n");
        appendBoard(out, "KILLS", Statistic.PLAYER_KILLS);
        appendBoard(out, "DEATHS", Statistic.DEATHS);
        appendBoard(out, "MOB KILLS", Statistic.MOB_KILLS);
        appendBoard(out, "PLAYTIME", Statistic.PLAY_ONE_MINUTE);
        return out.toString().stripTrailing();
    }

    private void appendBoard(StringBuilder out, String label, Statistic stat) {
        int limit = Math.max(1, Math.min(10, config.getInt("holograms.entries", 3)));
        out.append("\n").append(color("&e&lTOP " + label)).append("\n");
        List<LeaderboardService.Entry> entries = new LeaderboardService().top(stat, limit);
        if (entries.isEmpty()) {
            out.append(color("&7No data yet")).append("\n");
            return;
        }
        int rank = 1;
        for (LeaderboardService.Entry entry : entries) {
            String value = stat == Statistic.PLAY_ONE_MINUTE
                    ? formatPlaytime(entry.value()) : Integer.toString(entry.value());
            out.append(color("&f" + rank++ + ". &b" + entry.player() + " &7- &a" + value)).append("\n");
        }
    }

    private String formatPlaytime(int ticks) {
        long totalMinutes = Math.max(0, ticks) / (20L * 60L);
        long hours = totalMinutes / 60L;
        long minutes = totalMinutes % 60L;
        return hours + "h " + minutes + "m";
    }

    private String color(String input) {
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    private void save() {
        try { config.save(file); }
        catch (IOException ex) { plugin.getLogger().warning("Could not save leaderboard.yml: " + ex.getMessage()); }
    }
}
