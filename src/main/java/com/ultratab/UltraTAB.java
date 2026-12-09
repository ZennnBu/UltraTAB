package com.ultratab;

import com.ultratab.commands.UltraTabCommand;
import com.ultratab.permissions.PermissionManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class UltraTAB extends JavaPlugin {
 private PermissionManager permissions;
 private final Map<UUID,BossBar> bars=new ConcurrentHashMap<>();
 public void onEnable(){ saveDefaultConfig(); saveIfMissing("groups.yml"); saveIfMissing("users.yml"); permissions=new PermissionManager(this); permissions.load(); UltraTabCommand executor=new UltraTabCommand(this); getCommand("tb").setExecutor(executor); getCommand("ultratab").setExecutor(executor); getServer().getPluginManager().registerEvents(new DisplayListener(this),this); long period=Math.max(10,getConfig().getLong("settings.update-interval-ticks",20)); getServer().getScheduler().runTaskTimer(this,this::refreshDisplays,1,period); getLogger().info("UltraTAB enabled."); }
 private void saveIfMissing(String n){if(!new java.io.File(getDataFolder(),n).exists())saveResource(n,false);}
 public void onDisable(){if(permissions!=null)permissions.save();bars.values().forEach(BossBar::removeAll);}
 public PermissionManager permissions(){return permissions;}
 public String color(String s){return ChatColor.translateAlternateColorCodes('&',s==null?"":s);}
 public String parse(Player p,String s){if(s==null)return "";return color(s.replace("%player_name%",p.getName()).replace("%online%",String.valueOf(Bukkit.getOnlinePlayers().size())).replace("%ultratab_group%",permissions.getPrimaryGroup(p.getUniqueId())).replace("%ultratab_prefix%",permissions.getPrefix(p.getUniqueId())).replace("%ultratab_suffix%",permissions.getSuffix(p.getUniqueId())).replace("%date%",LocalDate.now().toString()));}
 private net.kyori.adventure.text.Component textLines(Player p,String path){return net.kyori.adventure.text.Component.text(String.join("\n",getConfig().getStringList(path).stream().map(x->parse(p,x)).toList()));}
 public void refreshDisplays(){for(Player p:Bukkit.getOnlinePlayers()){permissions.apply(p);if(getConfig().getBoolean("displays.tab.enabled",true)){p.sendPlayerListHeaderAndFooter(textLines(p,"displays.tab.header"),textLines(p,"displays.tab.footer"));p.setPlayerListName(parse(p,"%ultratab_prefix%%player_name%%ultratab_suffix%"));}if(getConfig().getBoolean("displays.scoreboard.enabled",true))scoreboard(p);bossbar(p);if(getConfig().getBoolean("displays.actionbar.enabled",false))p.sendActionBar(net.kyori.adventure.text.Component.text(parse(p,getConfig().getString("displays.actionbar.message",""))));}}
 private void scoreboard(Player p){Scoreboard board=Bukkit.getScoreboardManager().getNewScoreboard();Objective o=board.registerNewObjective("ultratab","dummy",net.kyori.adventure.text.Component.text(parse(p,getConfig().getString("displays.scoreboard.title","&6SERVER"))));o.setDisplaySlot(DisplaySlot.SIDEBAR);int n=Math.min(15,getConfig().getStringList("displays.scoreboard.lines").size());for(String line:getConfig().getStringList("displays.scoreboard.lines")){if(n<=0)break;String v=parse(p,line);if(v.length()>40)v=v.substring(0,40);o.getScore(v+"§"+Integer.toHexString(n)).setScore(n--);}p.setScoreboard(board);}
 private void bossbar(Player p){if(!getConfig().getBoolean("displays.bossbar.enabled",false)){BossBar b=bars.remove(p.getUniqueId());if(b!=null)b.removePlayer(p);return;}BossBar b=bars.computeIfAbsent(p.getUniqueId(),id->{BarColor c;BarStyle s;try{c=BarColor.valueOf(getConfig().getString("displays.bossbar.color","YELLOW"));}catch(Exception e){c=BarColor.YELLOW;}try{s=BarStyle.valueOf(getConfig().getString("displays.bossbar.style","SOLID"));}catch(Exception e){s=BarStyle.SOLID;}return Bukkit.createBossBar("",c,s);});b.setTitle(parse(p,getConfig().getString("displays.bossbar.title","")));b.setProgress(Math.max(0,Math.min(1,getConfig().getDouble("displays.bossbar.progress",1))));if(!b.getPlayers().contains(p))b.addPlayer(p);}
 public void reloadAll(){reloadConfig();permissions.load();refreshDisplays();}
}
