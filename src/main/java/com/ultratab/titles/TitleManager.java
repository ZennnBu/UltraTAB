package com.ultratab.titles;

import com.ultratab.UltraTAB;
import org.bukkit.entity.Player;
import java.util.List;

/** Sends configured title sequences using the shared placeholder/animation pipeline. */
public final class TitleManager {
    private final UltraTAB plugin;
    public TitleManager(UltraTAB plugin) { this.plugin = plugin; }

    public void sendJoinTitle(Player player) {
        var cfg = plugin.titlesConfig();
        if (cfg == null || !cfg.getBoolean("titles.join.enabled", true)) return;
        String title = plugin.parse(player, cfg.getString("titles.join.title", "&6Welcome"));
        String subtitle = plugin.parse(player, cfg.getString("titles.join.subtitle", "&7%player_name%"));
        int fadeIn = Math.max(0, cfg.getInt("titles.join.fade-in", 10));
        int stay = Math.max(0, cfg.getInt("titles.join.stay", 50));
        int fadeOut = Math.max(0, cfg.getInt("titles.join.fade-out", 10));
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }
}
