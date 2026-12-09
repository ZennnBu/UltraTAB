package com.ultratab;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;

public final class SpawnManager {
    private final UltraTAB plugin;
    private final File file;
    private YamlConfiguration data;

    public SpawnManager(UltraTAB plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "spawn.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public boolean set(Location location) {
        if (location.getWorld() == null) return false;
        data.set("world", location.getWorld().getName());
        data.set("x", location.getX());
        data.set("y", location.getY());
        data.set("z", location.getZ());
        data.set("yaw", location.getYaw());
        data.set("pitch", location.getPitch());
        try { data.save(file); return true; }
        catch (IOException ex) {
            plugin.getLogger().severe("Could not save spawn location: " + ex.getMessage());
            return false;
        }
    }

    public boolean teleport(Player player) {
        String worldName = data.getString("world");
        World world = worldName == null ? null : Bukkit.getWorld(worldName);
        if (world == null || !data.contains("x")) return false;
        Location location = new Location(world, data.getDouble("x"), data.getDouble("y"),
                data.getDouble("z"), (float) data.getDouble("yaw"), (float) data.getDouble("pitch"));
        player.teleport(location);
        return true;
    }
}
