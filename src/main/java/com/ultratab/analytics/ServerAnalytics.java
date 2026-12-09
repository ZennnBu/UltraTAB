package com.ultratab.analytics;

import org.bukkit.Bukkit;

/** Lightweight server metrics snapshot used by displays and diagnostics. */
public final class ServerAnalytics {
    private ServerAnalytics() {}
    public static double tps() { return Math.min(20.0, Bukkit.getTPS()[0]); }
    public static long usedMemoryMb() {
        Runtime r = Runtime.getRuntime();
        return (r.totalMemory() - r.freeMemory()) / 1048576L;
    }
    public static long maxMemoryMb() { return Runtime.getRuntime().maxMemory() / 1048576L; }
    public static int onlinePlayers() { return Bukkit.getOnlinePlayers().size(); }
    public static int maxPlayers() { return Bukkit.getMaxPlayers(); }
}
