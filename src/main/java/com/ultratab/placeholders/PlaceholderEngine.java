package com.ultratab.placeholders;

import com.ultratab.UltraTAB;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.lang.management.ManagementFactory;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Built-in placeholders; external placeholder providers remain optional. */
public final class PlaceholderEngine {
    private final UltraTAB plugin;
    public PlaceholderEngine(UltraTAB plugin) { this.plugin = plugin; }

    public String apply(Player player, String input) {
        if (input == null) return "";
        String out = input;
        out = out.replace("%online%", Integer.toString(Bukkit.getOnlinePlayers().size()));
        out = out.replace("%max_players%", Integer.toString(Bukkit.getMaxPlayers()));
        out = out.replace("%server_name%", Bukkit.getServer().getName());
        out = out.replace("%date%", LocalDate.now().toString());
        out = out.replace("%time%", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        out = out.replace("%tps%", String.format(java.util.Locale.US, "%.1f", Bukkit.getTPS()[0]));
        out = out.replace("%ram_used_mb%", Long.toString((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576L));
        out = out.replace("%ram_max_mb%", Long.toString(Runtime.getRuntime().maxMemory() / 1048576L));
        if (player != null) {
            out = out.replace("%player_name%", player.getName())
                .replace("%player_uuid%", player.getUniqueId().toString())
                .replace("%player_world%", player.getWorld().getName())
                .replace("%player_x%", Integer.toString(player.getLocation().getBlockX()))
                .replace("%player_y%", Integer.toString(player.getLocation().getBlockY()))
                .replace("%player_z%", Integer.toString(player.getLocation().getBlockZ()))
                .replace("%player_health%", Integer.toString((int) Math.ceil(player.getHealth())))
                .replace("%player_level%", Integer.toString(player.getLevel()))
                .replace("%player_ping%", Integer.toString(player.getPing()))
                .replace("%ultratab_group%", plugin.permissions().getPrimaryGroup(player.getUniqueId()))
                .replace("%ultratab_prefix%", plugin.permissions().getPrefix(player.getUniqueId()))
                .replace("%ultratab_suffix%", plugin.permissions().getSuffix(player.getUniqueId()));
        }
        return out;
    }
}
