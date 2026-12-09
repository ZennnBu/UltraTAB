package com.ultratab.leaderboard;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.OfflinePlayer;
import java.util.Comparator;
import java.util.List;
/** Reads vanilla persistent statistics; no extra plugin/database required. */
public final class LeaderboardService {
 public record Entry(String player,int value){}
 public List<Entry> top(Statistic statistic,int limit){
  return java.util.Arrays.stream(Bukkit.getOfflinePlayers()).filter(p->p.getName()!=null)
   .map(p->new Entry(p.getName(),value(p,statistic))).sorted(Comparator.comparingInt(Entry::value).reversed())
   .limit(Math.max(1,Math.min(10,limit))).toList();
 }
 private int value(OfflinePlayer p,Statistic s){try{return p.getStatistic(s);}catch(IllegalArgumentException ex){return 0;}}
}