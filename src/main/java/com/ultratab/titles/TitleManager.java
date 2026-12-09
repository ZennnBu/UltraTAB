package com.ultratab.titles;

import com.ultratab.UltraTAB;
import org.bukkit.entity.Player;
import java.util.List;

/** Sends configured title sequences using the shared placeholder/animation pipeline. */
public final class TitleManager {
    private final UltraTAB plugin;
    public TitleManager(UltraTAB plugin) { this.plugin = plugin; }

    public void sendJoinTitle(Player player) {
        if (!plugin.getConfig().getBoolean("displays.title.enabled", false)) return;
        String title = plugin.parse(player, plugin.getConfig().getString("displays.title.title", "&6Welcome"));
        String subtitle = plugin.parse(player, plugin.getConfig().getString("displays.title.subtitle", "&7%player_name%"));
        int fadeIn = Math.max(0, plugin.getConfig().getInt("displays.title.fade-in", 10));
        int stay = Math.max(0, plugin.getConfig().getInt("displays.title.stay", 50));
        int fadeOut = Math.max(0, plugin.getConfig().getInt("displays.title.fade-out", 10));
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }
}
