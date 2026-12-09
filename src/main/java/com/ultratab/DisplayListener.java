package com.ultratab;
import org.bukkit.event.*;import org.bukkit.event.player.*;
public final class DisplayListener implements Listener{private final UltraTAB plugin;public DisplayListener(UltraTAB p){plugin=p;}
 @EventHandler public void join(PlayerJoinEvent e){if(plugin.getConfig().getBoolean("displays.join-quit.enabled",true))e.joinMessage(plugin.color(plugin.parse(e.getPlayer(),plugin.getConfig().getString("displays.join-quit.join","&a+ %player_name%"))));plugin.getServer().getScheduler().runTask(plugin,plugin::refreshDisplays);}
 @EventHandler public void quit(PlayerQuitEvent e){if(plugin.getConfig().getBoolean("displays.join-quit.enabled",true))e.quitMessage(plugin.color(plugin.parse(e.getPlayer(),plugin.getConfig().getString("displays.join-quit.quit","&c- %player_name%"))));}
 @EventHandler public void chat(AsyncPlayerChatEvent e){if(!plugin.getConfig().getBoolean("displays.chat.enabled",true))return;String f=plugin.getConfig().getString("displays.chat.format","%player_name%: %message%");e.setFormat(plugin.parse(e.getPlayer(),f).replace("%message%","%2$s"));}}
