package com.ultratab.nametags;
import com.ultratab.UltraTAB;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;
import java.io.File;
import java.util.Locale;
public final class NametagManager {
 private final UltraTAB plugin; private final YamlConfiguration config;
 public NametagManager(UltraTAB plugin){this.plugin=plugin;config=YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(),"nametags.yml"));}
 public void refresh(){
  if(!config.getBoolean("nametags.enabled",true)||!config.getBoolean("nametags.team-prefix-suffix",true))return;
  for(Player viewer:Bukkit.getOnlinePlayers()){
   Scoreboard board=viewer.getScoreboard();
   for(Player target:Bukkit.getOnlinePlayers()){
    String group=plugin.permissions().getPrimaryGroup(target.getUniqueId());
    String teamName=("ut_"+group.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]","_"));
    if(teamName.length()>16)teamName=teamName.substring(0,16);
    for(Team old:board.getTeams())if(old.getName().startsWith("ut_")&&old.hasEntry(target.getName())&&!old.getName().equals(teamName))old.removeEntry(target.getName());
    Team team=board.getTeam(teamName);if(team==null)team=board.registerNewTeam(teamName);
    team.prefix(net.kyori.adventure.text.Component.text(plugin.parse(target,plugin.permissions().getPrefix(target.getUniqueId()))));
    team.suffix(net.kyori.adventure.text.Component.text(plugin.parse(target,plugin.permissions().getSuffix(target.getUniqueId()))));
    team.setOption(Team.Option.COLLISION_RULE,config.getBoolean("nametags.collision",true)?Team.OptionStatus.ALWAYS:Team.OptionStatus.NEVER);
    if(!team.hasEntry(target.getName()))team.addEntry(target.getName());
   }
  }
 }
}