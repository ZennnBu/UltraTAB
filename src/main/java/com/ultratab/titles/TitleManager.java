package com.ultratab.titles;

import com.ultratab.UltraTAB;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

/** Sends configured title sequences using the shared placeholder/animation pipeline. */
public final class TitleManager {
    private final UltraTAB plugin;
    public TitleManager(UltraTAB plugin) { this.plugin = plugin; }

    public void sendJoinTitle(Player player) {
        var cfg = plugin.titlesConfig();
        if (cfg == null || !cfg.getBoolean("titles.join.enabled", true)) return;
        List<Map<?, ?>> sequence = cfg.getMapList("titles.join.sequence");
        if (!sequence.isEmpty()) {
            long delay = 0L;
            for (Map<?, ?> frame : sequence) {
                long wait = delay;
                String title = String.valueOf(frame.containsKey("title") ? frame.get("title") : "&6Welcome");
                String subtitle = String.valueOf(frame.containsKey("subtitle") ? frame.get("subtitle") : "");
                int fadeIn = Math.max(0, number(frame.get("fade-in"), cfg.getInt("titles.join.fade-in", 10)));
                int stay = Math.max(0, number(frame.get("stay"), cfg.getInt("titles.join.stay", 50)));
                int fadeOut = Math.max(0, number(frame.get("fade-out"), cfg.getInt("titles.join.fade-out", 10)));
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (!player.isOnline()) return;
                    player.sendTitle(plugin.parse(player, title), plugin.parse(player, subtitle), fadeIn, stay, fadeOut);
                }, wait);
                delay += Math.max(1L, number(frame.get("delay-ticks"), 60));
            }
            return;
        }
        String title = plugin.parse(player, cfg.getString("titles.join.title", "&6Welcome"));
        String subtitle = plugin.parse(player, cfg.getString("titles.join.subtitle", "&7%player_name%"));
        int fadeIn = Math.max(0, cfg.getInt("titles.join.fade-in", 10));
        int stay = Math.max(0, cfg.getInt("titles.join.stay", 50));
        int fadeOut = Math.max(0, cfg.getInt("titles.join.fade-out", 10));
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    private int number(Object value, int fallback) {
        return value instanceof Number number ? number.intValue() : fallback;
    }
}
