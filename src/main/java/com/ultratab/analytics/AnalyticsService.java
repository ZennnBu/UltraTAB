package com.ultratab.analytics;
import org.bukkit.Bukkit;
import org.bukkit.World;
/** Lightweight live server metrics. */
public final class AnalyticsService {
 private final long started=System.currentTimeMillis();
 public int online(){return Bukkit.getOnlinePlayers().size();}
 public double tps(){return Bukkit.getTPS()[0];}
 public long usedMemoryMb(){Runtime r=Runtime.getRuntime();return (r.totalMemory()-r.freeMemory())/1048576L;}
 public long maxMemoryMb(){return Runtime.getRuntime().maxMemory()/1048576L;}
 public long uptimeSeconds(){return (System.currentTimeMillis()-started)/1000L;}
 public int worldCount(){return Bukkit.getWorlds().size();}
 public int loadedChunks(){return Bukkit.getWorlds().stream().mapToInt(world -> world.getLoadedChunks().length).sum();}
}