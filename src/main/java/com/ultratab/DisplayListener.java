package com.ultratab;

import com.ultratab.titles.TitleManager;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class DisplayListener implements Listener {
    private final UltraTAB plugin;
    public DisplayListener(UltraTAB plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.permissions().apply(event.getPlayer());
        if (plugin.getConfig().getBoolean("displays.join-quit.enabled", true)) {
            String path = event.getPlayer().hasPlayedBefore() ? "displays.join-quit.join" : "messages.first-join";
            String fallback = event.getPlayer().hasPlayedBefore() ? "&a+ %player_name%" : "&aWelcome %player_name%!";
            event.joinMessage(Component.text(plugin.parse(event.getPlayer(), plugin.getConfig().getString(path, fallback))));
        }
        new TitleManager(plugin).sendJoinTitle(event.getPlayer());
        plugin.getServer().getScheduler().runTask(plugin, plugin::refreshDisplays);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.permissions().unapply(event.getPlayer());
        plugin.removePlayerBars(event.getPlayer());
        if (plugin.getConfig().getBoolean("displays.join-quit.enabled", true)) {
            event.quitMessage(Component.text(plugin.parse(event.getPlayer(),
                    plugin.getConfig().getString("displays.join-quit.quit", "&c- %player_name%"))));
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        String message = plugin.getConfig().getString("messages.death", "");
        if (!message.isBlank()) event.deathMessage(Component.text(plugin.parse(event.getEntity(), message)));
    }

    @EventHandler
    public void onChat(PlayerChatEvent event) {
        String format = plugin.chatFormat(event.getPlayer());
        String style = plugin.chatStyles().messagePrefix(event.getPlayer().getUniqueId());
        if (format == null) {
            if (style.isEmpty()) return;
            format = "%1$s: %message%";
        }
        event.setFormat(format.replace("%message%", style + "%2$s" + org.bukkit.ChatColor.RESET));
    }
}